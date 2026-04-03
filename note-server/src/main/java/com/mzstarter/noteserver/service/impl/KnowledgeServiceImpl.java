package com.mzstarter.noteserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.constant.CommonConstant;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.noteserver.entity.Knowledge;
import com.mzstarter.noteserver.entity.dto.KnowledgeDTO;
import com.mzstarter.noteserver.entity.query.KnowledgeQuery;
import com.mzstarter.noteserver.entity.vo.KnowledgeVO;
import com.mzstarter.noteserver.mapper.KnowledgeMapper;
import com.mzstarter.noteserver.service.KnowledgeService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识文档Service实现
 */
@Service
public class KnowledgeServiceImpl extends ServiceImpl<KnowledgeMapper, Knowledge> implements KnowledgeService {

    @Override
    public PageResult<KnowledgeVO> pageList(KnowledgeQuery query) {
        Page<Knowledge> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Knowledge::getTitle, query.getKeyword())
                    .or()
                    .like(Knowledge::getContent, query.getKeyword())
            );
        }
        
        // 分类筛选
        if (StringUtils.hasText(query.getCategory())) {
            wrapper.eq(Knowledge::getCategory, query.getCategory());
        }
        
        // 状态筛选（默认只显示已发布）
        if (query.getStatus() != null) {
            wrapper.eq(Knowledge::getStatus, query.getStatus());
        } else {
            // 前台默认只查已发布文档，后台管理可显式传 status
            wrapper.in(Knowledge::getStatus, CommonConstant.KNOWLEDGE_PUBLISHED, CommonConstant.KNOWLEDGE_OFFLINE);
        }
        
        // 作者筛选
        if (query.getAuthorId() != null) {
            wrapper.eq(Knowledge::getAuthorId, query.getAuthorId());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Knowledge::getCreateTime);
        
        Page<Knowledge> result = page(page, wrapper);
        
        List<KnowledgeVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), 
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public KnowledgeVO getDetail(Long id) {
        Knowledge knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException("文档不存在");
        }
        return toVO(knowledge);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addKnowledge(KnowledgeDTO dto) {
        Knowledge knowledge = new Knowledge();
        BeanUtils.copyProperties(dto, knowledge);
        
        // 设置默认值
        if (knowledge.getViews() == null) {
            knowledge.setViews(0);
        }
        if (knowledge.getLikes() == null) {
            knowledge.setLikes(0);
        }
        if (knowledge.getStatus() == null) {
            knowledge.setStatus(CommonConstant.KNOWLEDGE_DRAFT);
        }
        
        // 自动生成摘要
        if (!StringUtils.hasText(knowledge.getSummary()) && StringUtils.hasText(knowledge.getContent())) {
            String content = stripMarkdown(knowledge.getContent());
            knowledge.setSummary(content.length() > 200 ? content.substring(0, 200) + "..." : content);
        }
        
        // 填充作者信息（如果 dto 未提供，从 authorId 查询）
        if (knowledge.getAuthorId() != null && !StringUtils.hasText(knowledge.getAuthorName())) {
            // authorName 和 authorAvatar 由网关透传或前端传入，此处仅作兜底
            knowledge.setAuthorName(dto.getAuthorName());
            knowledge.setAuthorAvatar(dto.getAuthorAvatar());
        }
        
        save(knowledge);
        return knowledge.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateKnowledge(Long id, KnowledgeDTO dto) {
        Knowledge knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException("文档不存在");
        }
        
        if (StringUtils.hasText(dto.getTitle())) {
            knowledge.setTitle(dto.getTitle());
        }
        if (StringUtils.hasText(dto.getContent())) {
            knowledge.setContent(dto.getContent());
            // 更新摘要
            String content = stripMarkdown(dto.getContent());
            knowledge.setSummary(content.length() > 200 ? content.substring(0, 200) + "..." : content);
        }
        if (StringUtils.hasText(dto.getSummary())) {
            knowledge.setSummary(dto.getSummary());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            knowledge.setCategory(dto.getCategory());
        }
        if (StringUtils.hasText(dto.getTags())) {
            knowledge.setTags(dto.getTags());
        }
        if (dto.getStatus() != null) {
            knowledge.setStatus(dto.getStatus());
        }
        if (StringUtils.hasText(dto.getCoverImage())) {
            knowledge.setCoverImage(dto.getCoverImage());
        }
        if (dto.getAuthorId() != null) {
            knowledge.setAuthorId(dto.getAuthorId());
        }
        if (StringUtils.hasText(dto.getAuthorName())) {
            knowledge.setAuthorName(dto.getAuthorName());
        }
        if (StringUtils.hasText(dto.getAuthorAvatar())) {
            knowledge.setAuthorAvatar(dto.getAuthorAvatar());
        }
        
        updateById(knowledge);
    }

    @Override
    public void deleteKnowledge(Long id) {
        Knowledge knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException("文档不存在");
        }
        removeById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Knowledge knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException("文档不存在");
        }
        if (status != CommonConstant.KNOWLEDGE_DRAFT 
                && status != CommonConstant.KNOWLEDGE_PUBLISHED 
                && status != CommonConstant.KNOWLEDGE_OFFLINE) {
            throw new BusinessException("无效的状态值");
        }
        knowledge.setStatus(status);
        updateById(knowledge);
    }

    @Override
    public void incrementViews(Long id) {
        // 使用 SQL 原子更新，避免并发问题
        baseMapper.incrementViews(id);
    }

    @Override
    public void like(Long id) {
        // 使用 SQL 原子更新，避免并发问题
        int rows = baseMapper.incrementLikes(id);
        if (rows == 0) {
            throw new BusinessException("文档不存在");
        }
    }

    @Override
    public void unlike(Long id) {
        int rows = baseMapper.decrementLikes(id);
        if (rows == 0) {
            throw new BusinessException("文档不存在");
        }
    }

    @Override
    public List<String> getAllCategories() {
        return baseMapper.selectAllCategories();
    }

    @Override
    public long countTotal() {
        return count();
    }

    @Override
    public PageResult<KnowledgeVO> getUserKnowledge(Long userId, KnowledgeQuery query) {
        query.setAuthorId(userId);
        // 用户文档查询不受状态限制（查看自己的所有文档）
        query.setStatus(null);
        return pageList(query);
    }

    @Override
    public PageResult<KnowledgeVO> getHotDocuments(int limit) {
        Page<Knowledge> page = new Page<>(1, limit);
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Knowledge::getStatus, CommonConstant.KNOWLEDGE_PUBLISHED)
               .orderByDesc(Knowledge::getViews, Knowledge::getLikes)
               .orderByDesc(Knowledge::getCreateTime);
        
        Page<Knowledge> result = page(page, wrapper);
        List<KnowledgeVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), 1, limit);
    }

    /**
     * 去除Markdown标记生成纯文本摘要
     */
    private String stripMarkdown(String content) {
        if (content == null) return "";
        return content
                .replaceAll("#", "")
                .replaceAll("\\*", "")
                .replaceAll("`", "")
                .replaceAll("\\[.*?\\]\\(.*?\\)", "")
                .replaceAll("\n", " ")
                .trim();
    }

    /**
     * 实体转VO
     */
    private KnowledgeVO toVO(Knowledge knowledge) {
        KnowledgeVO vo = new KnowledgeVO();
        BeanUtils.copyProperties(knowledge, vo);
        return vo;
    }
}
