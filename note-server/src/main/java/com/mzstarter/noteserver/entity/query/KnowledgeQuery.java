package com.mzstarter.noteserver.entity.query;

import com.mzstarter.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识文档查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class KnowledgeQuery extends PageQuery {
    /**
     * 分类
     */
    private String category;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 作者ID
     */
    private Long authorId;
}
