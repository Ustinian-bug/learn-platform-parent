package com.mzstarter.noteserver.controller;

import com.mzstarter.common.constant.AuthConstant;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.noteserver.entity.dto.KnowledgeDTO;
import com.mzstarter.noteserver.entity.query.KnowledgeQuery;
import com.mzstarter.noteserver.entity.vo.KnowledgeVO;
import com.mzstarter.noteserver.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    /** 分页查询知识文档列表 */
    @GetMapping("/list")
    public R<PageResult<KnowledgeVO>> list(KnowledgeQuery query) {
        return R.ok(knowledgeService.pageList(query));
    }

    /** 获取文档详情 */
    @GetMapping("/{id}")
    public R<KnowledgeVO> detail(@PathVariable Long id) {
        KnowledgeVO vo = knowledgeService.getDetail(id);
        knowledgeService.incrementViews(id);
        return R.ok(vo);
    }

    /** 新增文档 */
    @PostMapping
    public R<Long> add(
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr,
            @RequestBody KnowledgeDTO dto) {
        // 从网关透传的 header 中注入 authorId
        if (userIdStr != null && dto.getAuthorId() == null) {
            dto.setAuthorId(Long.parseLong(userIdStr));
        }
        return R.ok(knowledgeService.addKnowledge(dto));
    }

    /** 更新文档 */
    @PutMapping("/{id}")
    public R<?> update(
            @PathVariable Long id,
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr,
            @RequestBody KnowledgeDTO dto) {
        // 权限校验：非作者不能编辑（admin 跳过）
        KnowledgeVO existing = knowledgeService.getDetail(id);
        if (userIdStr != null && existing.getAuthorId() != null) {
            Long currentUserId = Long.parseLong(userIdStr);
            if (!currentUserId.equals(existing.getAuthorId())) {
                return R.fail(403, "无权编辑此文档");
            }
        }
        knowledgeService.updateKnowledge(id, dto);
        return R.ok();
    }

    /** 删除文档 */
    @DeleteMapping("/{id}")
    public R<?> delete(
            @PathVariable Long id,
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr) {
        // 权限校验：非作者不能删除（admin 跳过）
        KnowledgeVO existing = knowledgeService.getDetail(id);
        if (userIdStr != null && existing.getAuthorId() != null) {
            Long currentUserId = Long.parseLong(userIdStr);
            if (!currentUserId.equals(existing.getAuthorId())) {
                return R.fail(403, "无权删除此文档");
            }
        }
        knowledgeService.deleteKnowledge(id);
        return R.ok();
    }

    /** 修改文档状态 */
    @PutMapping("/{id}/status")
    public R<?> changeStatus(@PathVariable Long id, @RequestBody KnowledgeDTO dto) {
        knowledgeService.changeStatus(id, dto.getStatus());
        return R.ok();
    }

    /** 点赞 */
    @PostMapping("/{id}/like")
    public R<?> like(@PathVariable Long id) {
        knowledgeService.like(id);
        return R.ok();
    }

    /** 取消点赞 */
    @PostMapping("/{id}/unlike")
    public R<?> unlike(@PathVariable Long id) {
        knowledgeService.unlike(id);
        return R.ok();
    }

    /** 获取所有分类 */
    @GetMapping("/categories")
    public R<List<String>> categories() {
        return R.ok(knowledgeService.getAllCategories());
    }

    /** 获取文档总数 */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(knowledgeService.countTotal());
    }

    /** 获取热门文档 */
    @GetMapping("/hot")
    public R<PageResult<KnowledgeVO>> hot(@RequestParam(defaultValue = "5") int limit) {
        return R.ok(knowledgeService.getHotDocuments(limit));
    }

    /** 获取用户的文档列表 */
    @GetMapping("/user/{userId}")
    public R<PageResult<KnowledgeVO>> userKnowledge(
            @PathVariable Long userId, KnowledgeQuery query) {
        return R.ok(knowledgeService.getUserKnowledge(userId, query));
    }

    /** 获取当前登录用户的文档列表 */
    @GetMapping("/my")
    public R<PageResult<KnowledgeVO>> myKnowledge(
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr,
            KnowledgeQuery query) {
        if (userIdStr == null) return R.fail(401, "未登录");
        query.setAuthorId(Long.parseLong(userIdStr));
        // 查看自己的文档不受状态限制
        query.setStatus(null);
        return R.ok(knowledgeService.pageList(query));
    }
}
