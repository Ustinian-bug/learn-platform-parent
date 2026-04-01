package com.mzstarter.resourceserver.entity.dto;

import lombok.Data;

/**
 * 资源DTO
 */
@Data
public class ResourceDTO {
    private Long id;
    private String name;
    private String url;
    private String type;
    private Long size;
    private Long uploaderId;
    private String uploaderName;
    private String category;
}
