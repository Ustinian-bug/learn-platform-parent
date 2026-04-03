package com.mzstarter.resourceserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.resourceserver.entity.Resource;
import com.mzstarter.resourceserver.entity.dto.ResourceDTO;
import com.mzstarter.resourceserver.entity.query.ResourceQuery;
import com.mzstarter.resourceserver.entity.vo.ResourceVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 资源Service
 */
public interface ResourceService extends IService<Resource> {
    
    /**
     * 分页查询资源
     */
    PageResult<ResourceVO> pageList(ResourceQuery query);
    
    /**
     * 获取资源详情
     */
    ResourceVO getDetail(Long id);
    
    /**
     * 新增资源（手动添加）
     */
    Long addResource(ResourceDTO dto);
    
    /**
     * 上传资源文件（自动识别类型和大小）
     */
    Map<String, Object> uploadResource(MultipartFile file, String category, Long uploaderId, String uploaderName);
    
    /**
     * 更新资源
     */
    void updateResource(Long id, ResourceDTO dto);
    
    /**
     * 删除资源
     */
    void deleteResource(Long id);
    
    /**
     * 增加下载次数
     */
    void incrementDownloadCount(Long id);
    
    /**
     * 获取所有分类
     */
    List<String> getAllCategories();
    
    /**
     * 获取所有资源类型
     */
    List<String> getAllTypes();
    
    /**
     * 获取资源总数
     */
    long countTotal();

    /**
     * 获取资源统计（按类型分组）
     */
    Map<String, Object> getStats();
}
