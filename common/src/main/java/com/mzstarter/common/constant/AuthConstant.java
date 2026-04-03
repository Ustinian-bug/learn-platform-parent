package com.mzstarter.common.constant;

/**
 * 权限认证常量
 */
public interface AuthConstant {

    /** 请求头 token */
    String TOKEN_HEADER = "token";

    /** 网关传递给微服务的用户ID */
    String USER_ID_HEADER = "userId";

    /** 角色请求头 */
    String ROLES_HEADER = "roles";

    /** 权限请求头 */
    String PERMS_HEADER = "perms";

    /** 白名单接口（无需 token，支持 Ant 风格通配符 * 和 **） */
    String[] WHITE_LIST = {
            "/api/auth/wxLogin",
            "/api/auth/login",
            "/api/auth/refreshToken",
            "/api/auth/logout",
            "/api/question/list",
            "/api/question/categories",
            "/api/question/random",
            "/api/question/count",
            "/api/question/count-by-category",
            "/api/knowledge/list",
            "/api/knowledge/categories",
            "/api/knowledge/count",
            "/api/knowledge/hot",
            "/api/knowledge/*",
            "/api/resource/list",
            "/api/resource/categories",
            "/api/resource/types",
            "/api/resource/count",
            "/api/resource/stats",
            "/api/resource/uploads/**"   // 静态资源文件
    };
}
