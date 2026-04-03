package com.mzstarter.noteserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.noteserver.entity.Knowledge;
import com.mzstarter.noteserver.entity.dto.KnowledgeDTO;
import com.mzstarter.noteserver.entity.query.KnowledgeQuery;
import com.mzstarter.noteserver.entity.vo.KnowledgeVO;

import java.util.List;

/**
 * 知识文档Service
 */
public interface KnowledgeService extends IService<Knowledge> {
    
    /**
     * 分页查询知识文档
     */
    PageResult<KnowledgeVO> pageList(KnowledgeQuery query);
    
    /**
     * 获取文档详情
     */
    KnowledgeVO getDetail(Long id);
    
    /**
     * 新增文档
     */
    Long addKnowledge(KnowledgeDTO dto);
    
    /**
     * 更新文档
     */
    void updateKnowledge(Long id, KnowledgeDTO dto);
    
    /**
     * 删除文档
     */
    void deleteKnowledge(Long id);
    
    /**
     * 修改文档状态
     */
    void changeStatus(Long id, Integer status);
    
    /**
     * 增加浏览量
     */
    void incrementViews(Long id);
    
    /**
     * 点赞
     */
    void like(Long id);
    
    /**
     * 取消点赞
     */
    void unlike(Long id);
    
    /**
     * 获取所有分类
     */
    List<String> getAllCategories();
    
    /**
     * 获取文档总数
     */
    long countTotal();
    
    /**
     * 获取用户的文档列表
     */
    PageResult<KnowledgeVO> getUserKnowledge(Long userId, KnowledgeQuery query);

    /**
     * 获取热门文档（按浏览量或点赞数排序）
     */
    PageResult<KnowledgeVO> getHotDocuments(int limit);
}
