package com.mzstarter.questionserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 答题记录实体
 */
@Data
@TableName("answer_record")
public class AnswerRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    private Integer questionType;
    private String category;
    private String userAnswer;
    private String correctAnswer;
    private Integer isCorrect;
    private Integer timeCost;
    private Integer score;
    private String explanation;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
