package com.mzstarter.questionserver.entity.vo;

import lombok.Data;

/**
 * 答题结果VO
 */
@Data
public class AnswerResultVO {

    /** 正确数量 */
    private Integer correctCount;

    /** 错误数量 */
    private Integer wrongCount;

    /** 总题数 */
    private Integer totalCount;

    /** 正确率 */
    private Integer correctRate;

    /** 总耗时（秒） */
    private Integer totalTime;

    /** 平均耗时（秒） */
    private Integer avgTime;

    /** 简单题正确数 */
    private Integer easyCorrect;

    /** 简单题错误数 */
    private Integer easyWrong;

    /** 中等题正确数 */
    private Integer mediumCorrect;

    /** 中等题错误数 */
    private Integer mediumWrong;

    /** 困难题正确数 */
    private Integer hardCorrect;

    /** 困难题错误数 */
    private Integer hardWrong;

    /** 错题ID列表 */
    private java.util.List<Long> wrongQuestionIds;
}
