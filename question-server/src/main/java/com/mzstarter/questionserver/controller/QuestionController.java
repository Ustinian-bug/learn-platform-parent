package com.mzstarter.questionserver.controller;

import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.questionserver.entity.dto.AnswerRecordDTO;
import com.mzstarter.questionserver.entity.dto.BatchAnswerDTO;
import com.mzstarter.questionserver.entity.dto.QuestionDTO;
import com.mzstarter.questionserver.entity.query.QuestionQuery;
import com.mzstarter.questionserver.entity.vo.AnswerResultVO;
import com.mzstarter.questionserver.entity.vo.QuestionVO;
import com.mzstarter.questionserver.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 题目管理控制器
 */
@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    /**
     * 分页查询题目列表
     */
    @GetMapping("/list")
    public R<PageResult<QuestionVO>> list(QuestionQuery query) {
        PageResult<QuestionVO> result = questionService.pageList(query);
        return R.ok(result);
    }

    /**
     * 获取题目详情
     */
    @GetMapping("/{id}")
    public R<QuestionVO> detail(@PathVariable Long id) {
        QuestionVO vo = questionService.getDetail(id);
        return R.ok(vo);
    }

    /**
     * 新增题目
     */
    @PostMapping
    public R<Long> add(@RequestBody QuestionDTO dto) {
        Long id = questionService.addQuestion(dto);
        return R.ok(id);
    }

    /**
     * 更新题目
     */
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody QuestionDTO dto) {
        questionService.updateQuestion(id, dto);
        return R.ok();
    }

    /**
     * 删除题目
     */
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return R.ok();
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public R<List<String>> categories() {
        return R.ok(questionService.getAllCategories());
    }

    /**
     * 随机获取题目（用于练习）
     */
    @GetMapping("/random")
    public R<List<QuestionVO>> random(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "10") int count) {
        List<QuestionVO> questions = questionService.getRandomQuestions(category, count);
        return R.ok(questions);
    }

    /**
     * 提交答案，增加使用次数
     */
    @PostMapping("/{id}/submit")
    public R<?> submit(@PathVariable Long id) {
        questionService.incrementUseCount(id);
        return R.ok();
    }

    /**
     * 获取题目总数
     */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(questionService.countTotal());
    }

    /**
     * 按分类统计题目数量
     */
    @GetMapping("/count-by-category")
    public R<List<QuestionService.CategoryCount>> countByCategory() {
        return R.ok(questionService.countByCategory());
    }

    /**
     * 批量提交答题记录，返回答题结果统计
     */
    @PostMapping("/submit-batch")
    public R<AnswerResultVO> submitBatch(@RequestBody BatchAnswerDTO dto) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            userId = 0L; // 未登录也允许答题
        }
        AnswerResultVO result = questionService.submitBatchAnswers(userId, dto.getRecords());
        return R.ok(result);
    }
}
