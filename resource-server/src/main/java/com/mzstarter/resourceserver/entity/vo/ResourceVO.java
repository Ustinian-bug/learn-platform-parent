package com.mzstarter.resourceserver.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资源VO
 */
@Data
public class ResourceVO {
    private Long id;
    private String name;
    private String url;
    private String originalName;
    private String type;
    private Long size;
    private String extension;
    private Long uploaderId;
    private String uploaderName;
    private Integer downloadCount;
    private String category;
    private String description;
    private String thumbnail;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 格式化的文件大小 */
    private String sizeFormatted;

    /** 类型文本 */
    private String typeText;

    /** 类型图标 */
    private String typeIcon;
}