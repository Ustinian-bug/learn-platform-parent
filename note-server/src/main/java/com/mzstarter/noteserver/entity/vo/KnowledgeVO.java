package com.mzstarter.noteserver.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识文档VO
 */
@Data
public class KnowledgeVO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Long authorId;
    private String authorName;
    private String authorAvatar;
    private String category;
    private String tags;
    private Integer views;
    private Integer likes;
    private Integer status;
    private String coverImage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
