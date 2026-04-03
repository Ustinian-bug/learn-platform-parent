package com.mzstarter.resourceserver.entity.query;

import com.mzstarter.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ResourceQuery extends PageQuery {
    /** 搜索关键词 */
    private String keyword;

    /** 资源类型 */
    private String type;

    /** 分类 */
    private String category;

    /** 上传者ID */
    private Long uploaderId;
}