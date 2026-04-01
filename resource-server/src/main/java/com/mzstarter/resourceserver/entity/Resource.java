package com.mzstarter.resourceserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mzstarter.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource")
public class Resource extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 资源名称
     */
    private String name;
    
    /**
     * 资源URL
     */
    private String url;
    
    /**
     * 资源类型：video/document/image/other
     */
    private String type;
    
    /**
     * 文件大小（字节）
     */
    private Long size;
    
    /**
     * 上传者ID
     */
    private Long uploaderId;
    
    /**
     * 上传者名称
     */
    private String uploaderName;
    
    /**
     * 下载次数
     */
    private Integer downloadCount;
    
    /**
     * 分类
     */
    private String category;
}
