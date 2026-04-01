package com.mzstarter.resourceserver.controller;

import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.resourceserver.entity.dto.ResourceDTO;
import com.mzstarter.resourceserver.entity.query.ResourceQuery;
import com.mzstarter.resourceserver.entity.vo.ResourceVO;
import com.mzstarter.resourceserver.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源管理控制器
 */
@RestController
@RequestMapping("/resource")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    /**
     * 分页查询资源列表
     */
    @GetMapping("/list")
    public R<PageResult<ResourceVO>> list(ResourceQuery query) {
        PageResult<ResourceVO> result = resourceService.pageList(query);
        return R.ok(result);
    }

    /**
     * 获取资源详情
     */
    @GetMapping("/{id}")
    public R<ResourceVO> detail(@PathVariable Long id) {
        ResourceVO vo = resourceService.getDetail(id);
        return R.ok(vo);
    }

    /**
     * 新增资源
     */
    @PostMapping
    public R<Long> add(@RequestBody ResourceDTO dto) {
        Long id = resourceService.addResource(dto);
        return R.ok(id);
    }

    /**
     * 更新资源
     */
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody ResourceDTO dto) {
        resourceService.updateResource(id, dto);
        return R.ok();
    }

    /**
     * 删除资源
     */
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return R.ok();
    }

    /**
     * 下载资源（增加下载次数）
     */
    @PostMapping("/{id}/download")
    public R<?> download(@PathVariable Long id) {
        resourceService.incrementDownloadCount(id);
        return R.ok();
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public R<List<String>> categories() {
        return R.ok(resourceService.getAllCategories());
    }

    /**
     * 获取所有资源类型
     */
    @GetMapping("/types")
    public R<List<String>> types() {
        return R.ok(resourceService.getAllTypes());
    }

    /**
     * 获取资源总数
     */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(resourceService.countTotal());
    }

    /**
     * 获取资源统计（按类型分组）
     */
    @GetMapping("/stats")
    public R<?> stats() {
        return R.ok(resourceService.getStats());
    }
}
