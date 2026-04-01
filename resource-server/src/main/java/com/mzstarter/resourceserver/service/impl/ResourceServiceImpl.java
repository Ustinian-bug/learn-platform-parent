package com.mzstarter.resourceserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.resourceserver.entity.Resource;
import com.mzstarter.resourceserver.entity.dto.ResourceDTO;
import com.mzstarter.resourceserver.entity.query.ResourceQuery;
import com.mzstarter.resourceserver.entity.vo.ResourceVO;
import com.mzstarter.resourceserver.mapper.ResourceMapper;
import com.mzstarter.resourceserver.service.ResourceService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 资源Service实现
 */
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {

    @Override
    public PageResult<ResourceVO> pageList(ResourceQuery query) {
        Page<Resource> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Resource::getName, query.getKeyword());
        }
        
        // 类型筛选
        if (StringUtils.hasText(query.getType())) {
            wrapper.eq(Resource::getType, query.getType());
        }
        
        // 分类筛选
        if (StringUtils.hasText(query.getCategory())) {
            wrapper.eq(Resource::getCategory, query.getCategory());
        }
        
        // 上传者筛选
        if (query.getUploaderId() != null) {
            wrapper.eq(Resource::getUploaderId, query.getUploaderId());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Resource::getCreateTime);
        
        Page<Resource> result = page(page, wrapper);
        
        List<ResourceVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), 
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public ResourceVO getDetail(Long id) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        return toVO(resource);
    }

    @Override
    public Long addResource(ResourceDTO dto) {
        Resource resource = new Resource();
        BeanUtils.copyProperties(dto, resource);
        
        // 设置默认值
        if (resource.getDownloadCount() == null) {
            resource.setDownloadCount(0);
        }
        
        save(resource);
        return resource.getId();
    }

    @Override
    public void updateResource(Long id, ResourceDTO dto) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        
        if (StringUtils.hasText(dto.getName())) {
            resource.setName(dto.getName());
        }
        if (StringUtils.hasText(dto.getUrl())) {
            resource.setUrl(dto.getUrl());
        }
        if (StringUtils.hasText(dto.getType())) {
            resource.setType(dto.getType());
        }
        if (dto.getSize() != null) {
            resource.setSize(dto.getSize());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            resource.setCategory(dto.getCategory());
        }
        
        updateById(resource);
    }

    @Override
    public void deleteResource(Long id) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        removeById(id);
    }

    @Override
    public void incrementDownloadCount(Long id) {
        Resource resource = getById(id);
        if (resource != null) {
            resource.setDownloadCount(resource.getDownloadCount() + 1);
            updateById(resource);
        }
    }

    @Override
    public List<String> getAllCategories() {
        return baseMapper.selectAllCategories();
    }

    @Override
    public List<String> getAllTypes() {
        return baseMapper.selectAllTypes();
    }

    @Override
    public long countTotal() {
        return count();
    }

    /**
     * 实体转VO
     */
    private ResourceVO toVO(Resource resource) {
        ResourceVO vo = new ResourceVO();
        BeanUtils.copyProperties(resource, vo);
        
        // 格式化文件大小
        if (resource.getSize() != null) {
            vo.setSizeFormatted(formatFileSize(resource.getSize()));
        }
        
        return vo;
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }

    @Override
    public Object getStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", count());
        List<String> types = getAllTypes();
        types.forEach(type -> {
            LambdaQueryWrapper<Resource> w = new LambdaQueryWrapper<>();
            w.eq(Resource::getType, type);
            stats.put(type + "Count", count(w));
        });
        return stats;
    }
}
