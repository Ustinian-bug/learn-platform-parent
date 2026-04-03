package com.mzstarter.questionserver.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 详细答题记录VO（用于查看单次练习的每道题详情）
 */
@Data
public class AnswerRecordDetailVO {
    private Long id;
    private Long userId;
    private String userName;
    private Long questionId;
    private String questionContent;
    private String questionType;
    private String category;
    private String userAnswer;
    private String correctAnswer;
    private Integer isCorrect;
    private Integer timeCost;
    private Integer score;
    private String explanation;
    private LocalDateTime createTime;
}