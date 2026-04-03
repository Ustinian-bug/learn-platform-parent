package com.mzstarter.questionserver.controller;

import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.questionserver.entity.dto.AnswerRecordDTO;
import com.mzstarter.questionserver.entity.dto.BatchAnswerDTO;
import com.mzstarter.questionserver.entity.dto.QuestionDTO;
import com.mzstarter.questionserver.entity.query.QuestionQuery;
import com.mzstarter.questionserver.entity.vo.AnswerRecordDetailVO;
import com.mzstarter.questionserver.entity.vo.AnswerResultVO;
import com.mzstarter.questionserver.entity.vo.QuestionVO;
import com.mzstarter.questionserver.entity.vo.PracticeHistoryVO;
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

    /**
     * 收藏题目
     */
    @PostMapping("/favorite")
    public R<?> addFavorite(@RequestBody FavoriteDTO dto) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        questionService.addFavorite(userId, dto.getQuestionId());
        return R.ok();
    }

    /**
     * 取消收藏
     */
    @PostMapping("/favorite/remove")
    public R<?> removeFavorite(@RequestBody FavoriteDTO dto) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        questionService.removeFavorite(userId, dto.getQuestionId());
        return R.ok();
    }

    /**
     * 获取用户收藏列表
     */
    @GetMapping("/favorites")
    public R<PageResult<QuestionVO>> getFavorites(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "15") int pageSize) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        return R.ok(questionService.getFavorites(userId, pageNum, pageSize));
    }

    /**
     * 获取用户错题列表
     */
    @GetMapping("/wrong")
    public R<PageResult<QuestionVO>> getWrongQuestions(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "15") int pageSize) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        return R.ok(questionService.getWrongQuestions(userId, pageNum, pageSize));
    }

    /**
     * 从错题本移除
     */
    @PostMapping("/wrong/remove")
    public R<?> removeWrongQuestion(@RequestBody WrongQuestionDTO dto) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        questionService.removeWrongQuestion(userId, dto.getQuestionId());
        return R.ok();
    }

    /**
     * 标记错题为已掌握/未掌握
     */
    @PostMapping("/wrong/master")
    public R<?> markMastered(@RequestBody MasteredDTO dto) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        questionService.markMastered(userId, dto.getQuestionId(), dto.getMastered());
        return R.ok();
    }

    /**
     * 获取用户答题历史
     */
    @GetMapping("/history")
    public R<PageResult<PracticeHistoryVO>> getPracticeHistory(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "15") int pageSize) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        return R.ok(questionService.getPracticeHistory(userId, pageNum, pageSize));
    }

    /**
     * 获取用户答题记录明细（每道题的作答详情）
     */
    @GetMapping("/records")
    public R<PageResult<AnswerRecordDetailVO>> getAnswerRecords(
            @RequestParam(required = false) Integer isCorrect,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = com.mzstarter.common.context.UserContext.getUserId();
        if (userId == null) {
            return R.fail("请先登录");
        }
        return R.ok(questionService.getAnswerRecordDetails(userId, isCorrect, pageNum, pageSize));
    }

    /**
     * 收藏请求DTO
     */
    @lombok.Data
    public static class FavoriteDTO {
        private Long questionId;
    }

    /**
     * 错题移除DTO
     */
    @lombok.Data
    public static class WrongQuestionDTO {
        private Long questionId;
    }

    /**
     * 错题掌握状态DTO
     */
    @lombok.Data
    public static class MasteredDTO {
        private Long questionId;
        private Integer mastered;
    }
}
