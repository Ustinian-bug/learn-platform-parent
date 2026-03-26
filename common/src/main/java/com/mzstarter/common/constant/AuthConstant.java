package com.mzstarter.common.constant;

/**
 * 权限认证常量
 */
public interface AuthConstant {

    /**
     * 请求头 token
     */
    String TOKEN_HEADER = "token";

    /**
     * 网关传递给微服务的用户ID
     */
    String USER_ID_HEADER = "userId";

    /**
     * 角色请求头
     */
    String ROLES_HEADER = "roles";

    /**
     * 权限请求头
     */
    String PERMS_HEADER = "perms";

    /**
     * 白名单接口
     */
    String[] WHITE_LIST = {
            "/api/auth/wxLogin",
            "/api/auth/refreshToken",
            "/api/note/public",
            "/api/question/public"
    };
}