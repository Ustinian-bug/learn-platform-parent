package com.mzstarter.resourceserver.entity.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 资源DTO
 */
@Data
public class ResourceDTO {
    private Long id;
    private String name;
    private String url;
    private String originalName;
    private String type;
    private Long size;
    private String extension;
    private Long uploaderId;
    private String uploaderName;
    private String category;
    private String description;
    private String thumbnail;

    // 上传专用（非数据库字段）
    private MultipartFile file;
}