package com.mzstarter.resourceserver.controller;

import com.mzstarter.common.constant.AuthConstant;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.resourceserver.entity.dto.ResourceDTO;
import com.mzstarter.resourceserver.entity.query.ResourceQuery;
import com.mzstarter.resourceserver.entity.vo.ResourceVO;
import com.mzstarter.resourceserver.service.ResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 资源管理控制器
 */
@Slf4j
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
        return R.ok(resourceService.pageList(query));
    }

    /**
     * 获取资源详情
     */
    @GetMapping("/{id}")
    public R<ResourceVO> detail(@PathVariable Long id) {
        return R.ok(resourceService.getDetail(id));
    }

    /**
     * 上传单个资源文件
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", required = false) String category,
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr) {
        
        Long userId = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            userId = Long.parseLong(userIdStr);
        }
        
        Map<String, Object> result = resourceService.uploadResource(file, category, userId, null);
        return R.ok(result);
    }

    /**
     * 批量上传资源文件
     */
    @PostMapping(value = "/upload/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<List<Map<String, Object>>> uploadBatch(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "category", required = false) String category,
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr) {
        
        Long userId = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            userId = Long.parseLong(userIdStr);
        }
        
        List<Map<String, Object>> results = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            try {
                Map<String, Object> result = resourceService.uploadResource(file, category, userId, null);
                results.add(result);
            } catch (Exception e) {
                log.error("文件上传失败: {}", file.getOriginalFilename(), e);
            }
        }
        return R.ok(results);
    }

    /**
     * 手动新增资源（外部链接）
     */
    @PostMapping
    public R<Long> add(@RequestBody ResourceDTO dto,
                       @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr) {
        if (userIdStr != null && dto.getUploaderId() == null) {
            dto.setUploaderId(Long.parseLong(userIdStr));
        }
        return R.ok(resourceService.addResource(dto));
    }

    /**
     * 更新资源信息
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
     * 批量删除资源
     */
    @DeleteMapping("/batch")
    public R<?> deleteBatch(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            resourceService.deleteResource(id);
        }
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
     * 获取我的资源列表
     */
    @GetMapping("/my")
    public R<PageResult<ResourceVO>> myResources(
            @RequestHeader(value = AuthConstant.USER_ID_HEADER, required = false) String userIdStr,
            ResourceQuery query) {
        if (userIdStr != null && !userIdStr.isEmpty()) {
            query.setUploaderId(Long.parseLong(userIdStr));
        }
        return R.ok(resourceService.pageList(query));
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
    public R<Map<String, Object>> stats() {
        return R.ok(resourceService.getStats());
    }
}