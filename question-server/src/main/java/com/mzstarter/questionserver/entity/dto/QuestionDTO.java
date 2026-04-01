package com.mzstarter.questionserver.entity.dto;

import lombok.Data;

/**
 * 题目DTO
 */
@Data
public class QuestionDTO {
    private Long id;
    private String content;
    private String answer;
    private String options;
    private Integer type;
    private String category;
    private String tags;
    private Integer difficulty;
    private String explanation;
}
