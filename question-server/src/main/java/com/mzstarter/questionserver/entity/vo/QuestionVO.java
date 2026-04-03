package com.mzstarter.questionserver.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 题目VO
 */
@Data
public class QuestionVO {
    private Long id;
    private String content;
    private String answer;
    private String options;
    private Integer type;
    private String category;
    private String tags;
    private Integer difficulty;
    private Integer useCount;
    private String explanation;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    // 错题本附加字段
    private Integer wrongCount;
    private Integer mastered;
}
