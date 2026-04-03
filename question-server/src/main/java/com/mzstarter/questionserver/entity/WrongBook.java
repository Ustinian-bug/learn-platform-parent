package com.mzstarter.questionserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 错题本实体
 */
@Data
@TableName("wrong_book")
public class WrongBook {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    private String category;
    private Integer wrongCount;
    private LocalDateTime lastWrongTime;
    private Integer mastered;
    private String note;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
