package com.mzstarter.userserver.entity.query;

import com.mzstarter.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {
    /**
     * 用户角色
     */
    private Integer role;
    
    /**
     * 用户状态
     */
    private Integer status;
}
