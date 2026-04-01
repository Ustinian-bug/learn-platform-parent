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
        
        // 状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(Knowledge::getStatus, query.getStatus());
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
            String content = knowledge.getContent();
            // 去除Markdown标记，截取前200字
            content = content.replaceAll("#", "")
                    .replaceAll("\\*", "")
                    .replaceAll("`", "")
                    .replaceAll("\\[.*?\\]\\(.*?\\)", "")
                    .replaceAll("\n", " ")
                    .trim();
            knowledge.setSummary(content.length() > 200 ? content.substring(0, 200) + "..." : content);
        }
        
        save(knowledge);
        return knowledge.getId();
    }

    @Override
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
            String content = dto.getContent()
                    .replaceAll("#", "")
                    .replaceAll("\\*", "")
                    .replaceAll("`", "")
                    .replaceAll("\\[.*?\\]\\(.*?\\)", "")
                    .replaceAll("\n", " ")
                    .trim();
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
        knowledge.setStatus(status);
        updateById(knowledge);
    }

    @Override
    public void incrementViews(Long id) {
        Knowledge knowledge = getById(id);
        if (knowledge != null) {
            knowledge.setViews(knowledge.getViews() + 1);
            updateById(knowledge);
        }
    }

    @Override
    public void like(Long id) {
        Knowledge knowledge = getById(id);
        if (knowledge != null) {
            knowledge.setLikes(knowledge.getLikes() + 1);
            updateById(knowledge);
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
        return pageList(query);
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
