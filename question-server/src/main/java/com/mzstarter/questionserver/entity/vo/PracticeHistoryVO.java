package com.mzstarter.questionserver.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 答题历史记录VO
 */
@Data
public class PracticeHistoryVO {
    private Long id;
    private Long userId;
    private String category;
    private Integer totalCount;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer correctRate;
    private Integer totalTime;
    private LocalDateTime createTime;
}
