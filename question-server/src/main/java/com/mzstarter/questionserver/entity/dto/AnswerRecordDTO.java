package com.mzstarter.questionserver.entity.dto;

import lombok.Data;

/**
 * 答题记录提交DTO
 */
@Data
public class AnswerRecordDTO {

    /** 题目ID */
    private Long questionId;

    /** 用户答案 */
    private String userAnswer;

    /** 是否正确: 0-错误 1-正确 */
    private Integer isCorrect;

    /** 耗时（秒） */
    private Integer timeCost;
}
