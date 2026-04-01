package com.mzstarter.questionserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mzstarter.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 题目实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("question")
public class Question extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 题目内容
     */
    private String content;
    
    /**
     * 题目答案
     */
    private String answer;
    
    /**
     * 选项（JSON格式）
     */
    private String options;
    
    /**
     * 题目类型：1-选择题 2-多选题 3-判断题 4-编程题
     */
    private Integer type;
    
    /**
     * 分类
     */
    private String category;
    
    /**
     * 标签（逗号分隔）
     */
    private String tags;
    
    /**
     * 难度：1-简单 2-中等 3-困难
     */
    private Integer difficulty;
    
    /**
     * 使用次数
     */
    private Integer useCount;
    
    /**
     * 答案解析
     */
    private String explanation;
}
