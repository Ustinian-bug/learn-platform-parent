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
    private String type;
    private Long size;
    private Long uploaderId;
    private String uploaderName;
    private Integer downloadCount;
    private String category;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    /**
     * 格式化的文件大小
     */
    private String sizeFormatted;
}
