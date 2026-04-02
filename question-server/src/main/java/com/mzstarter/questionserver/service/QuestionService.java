package com.mzstarter.questionserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.questionserver.entity.Question;
import com.mzstarter.questionserver.entity.dto.QuestionDTO;
import com.mzstarter.questionserver.entity.query.QuestionQuery;
import com.mzstarter.questionserver.entity.dto.AnswerRecordDTO;
import com.mzstarter.questionserver.entity.vo.AnswerResultVO;
import com.mzstarter.questionserver.entity.vo.QuestionVO;

import java.util.List;

/**
 * 题目Service
 */
public interface QuestionService extends IService<Question> {
    
    /**
     * 分页查询题目
     */
    PageResult<QuestionVO> pageList(QuestionQuery query);
    
    /**
     * 获取题目详情
     */
    QuestionVO getDetail(Long id);
    
    /**
     * 新增题目
     */
    Long addQuestion(QuestionDTO dto);
    
    /**
     * 更新题目
     */
    void updateQuestion(Long id, QuestionDTO dto);
    
    /**
     * 删除题目
     */
    void deleteQuestion(Long id);
    
    /**
     * 获取所有分类
     */
    List<String> getAllCategories();
    
    /**
     * 随机获取题目（用于练习）
     */
    List<QuestionVO> getRandomQuestions(String category, int count);
    
    /**
     * 增加使用次数
     */
    void incrementUseCount(Long id);
    
    /**
     * 获取题目总数
     */
    long countTotal();
    
    /**
     * 按分类统计题目数量
     */
    List<CategoryCount> countByCategory();
    
    /**
     * 批量提交答题记录，返回答题结果统计
     */
    AnswerResultVO submitBatchAnswers(Long userId, List<AnswerRecordDTO> records);

    /**
     * 分类统计
     */
    class CategoryCount {
        private String category;
        private Long count;
        
        public CategoryCount(String category, Long count) {
            this.category = category;
            this.count = count;
        }
        
        public String getCategory() { return category; }
        public Long getCount() { return count; }
    }
}
