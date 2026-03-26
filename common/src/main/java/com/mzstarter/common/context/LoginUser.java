package com.mzstarter.common.context;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 登录用户信息（网关解析后传递给各个微服务）
 */
@Data
public class LoginUser implements Serializable {
    private Long userId;
    private String openid;
    private List<String> roles;   // 角色：user, admin
    private List<String> perms;   // 权限标识：note:add, note:edit
}