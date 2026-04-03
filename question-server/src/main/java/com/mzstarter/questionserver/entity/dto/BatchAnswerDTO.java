package com.mzstarter.questionserver.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量提交答题记录请求
 */
@Data
public class BatchAnswerDTO {

    /** 答题记录列表 */
    private List<AnswerRecordDTO> records;
}
