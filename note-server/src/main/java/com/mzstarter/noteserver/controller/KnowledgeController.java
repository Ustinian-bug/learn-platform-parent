package com.mzstarter.noteserver.controller;

import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.noteserver.entity.dto.KnowledgeDTO;
import com.mzstarter.noteserver.entity.query.KnowledgeQuery;
import com.mzstarter.noteserver.entity.vo.KnowledgeVO;
import com.mzstarter.noteserver.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识文档控制器
 */
@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    /**
     * 分页查询知识文档列表
     */
    @GetMapping("/list")
    public R<PageResult<KnowledgeVO>> list(KnowledgeQuery query) {
        PageResult<KnowledgeVO> result = knowledgeService.pageList(query);
        return R.ok(result);
    }

    /**
     * 获取文档详情
     */
    @GetMapping("/{id}")
    public R<KnowledgeVO> detail(@PathVariable Long id) {
        KnowledgeVO vo = knowledgeService.getDetail(id);
        // 增加浏览量
        knowledgeService.incrementViews(id);
        return R.ok(vo);
    }

    /**
     * 新增文档
     */
    @PostMapping
    public R<Long> add(@RequestBody KnowledgeDTO dto) {
        Long id = knowledgeService.addKnowledge(dto);
        return R.ok(id);
    }

    /**
     * 更新文档
     */
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody KnowledgeDTO dto) {
        knowledgeService.updateKnowledge(id, dto);
        return R.ok();
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        knowledgeService.deleteKnowledge(id);
        return R.ok();
    }

    /**
     * 修改文档状态
     */
    @PutMapping("/{id}/status")
    public R<?> changeStatus(@PathVariable Long id, @RequestBody KnowledgeDTO dto) {
        knowledgeService.changeStatus(id, dto.getStatus());
        return R.ok();
    }

    /**
     * 点赞
     */
    @PostMapping("/{id}/like")
    public R<?> like(@PathVariable Long id) {
        knowledgeService.like(id);
        return R.ok();
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public R<List<String>> categories() {
        return R.ok(knowledgeService.getAllCategories());
    }

    /**
     * 获取文档总数
     */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(knowledgeService.countTotal());
    }

    /**
     * 获取用户的文档列表
     */
    @GetMapping("/user/{userId}")
    public R<PageResult<KnowledgeVO>> userKnowledge(
            @PathVariable Long userId, KnowledgeQuery query) {
        PageResult<KnowledgeVO> result = knowledgeService.getUserKnowledge(userId, query);
        return R.ok(result);
    }
}
