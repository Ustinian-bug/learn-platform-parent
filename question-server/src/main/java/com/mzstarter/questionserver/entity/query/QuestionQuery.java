package com.mzstarter.questionserver.entity.query;

import com.mzstarter.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 题目查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class QuestionQuery extends PageQuery {
    /**
     * 题目类型
     */
    private Integer type;
    
    /**
     * 分类
     */
    private String category;
    
    /**
     * 难度
     */
    private Integer difficulty;
}
