package com.mzstarter.noteserver.entity.dto;

import lombok.Data;

/**
 * 知识文档DTO
 */
@Data
public class KnowledgeDTO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Long authorId;
    private String authorName;
    private String authorAvatar;
    private String category;
    private String tags;
    private Integer status;
    private String coverImage;
}
