package com.mzstarter.common.core;

import lombok.Data;

/**
 * 分页查询请求基类
 */
@Data
public class PageQuery {
    /**
     * 当前页码，默认1
     */
    private Integer pageNum = 1;

    /**
     * 每页数量，默认10
     */
    private Integer pageSize = 10;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 获取偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
