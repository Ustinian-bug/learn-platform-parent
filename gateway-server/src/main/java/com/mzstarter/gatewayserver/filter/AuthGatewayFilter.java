package com.mzstarter.gatewayserver.filter;

import com.mzstarter.common.constant.AuthConstant;
import com.mzstarter.common.context.LoginUser;
import com.mzstarter.common.core.R;
import com.mzstarter.common.enums.ResultCode;
import com.mzstarter.common.util.JsonUtil;
import com.mzstarter.common.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 网关统一鉴权过滤器
 */
@Component
public class AuthGatewayFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public AuthGatewayFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();
        ServerHttpResponse response = exchange.getResponse();

        // 1. 白名单直接放行
        if (Arrays.asList(AuthConstant.WHITE_LIST).contains(path)) {
            return chain.filter(exchange);
        }

        // 2. 获取Token
        String token = request.getHeaders().getFirst(AuthConstant.TOKEN_HEADER);
        if (!StringUtils.hasText(token)) {
            return unauthorized(response, "未提供token，请登录");
        }

        // 3. 解析Token
        LoginUser loginUser;
        try {
            Long userId = jwtUtil.getUserId(token);
            loginUser = new LoginUser();
            loginUser.setUserId(userId);

            // ===================== 扩展 =====================
            // 真实项目：通过 userId 调用 user-server 获取 roles + perms
            // 这里先默认给用户角色
            // loginUser.setRoles(List.of("user"));
            // loginUser.setPerms(List.of("note:list","note:add"));

        } catch (Exception e) {
            return unauthorized(response, "token无效或已过期");
        }

        // 4. 把用户信息放入请求头，透传给下游微服务
        ServerHttpRequest build = request.mutate()
                .header(AuthConstant.USER_ID_HEADER, loginUser.getUserId().toString())
                // .header(AuthConstant.ROLES_HEADER, JsonUtil.toJson(loginUser.getRoles()))
                // .header(AuthConstant.PERMS_HEADER, JsonUtil.toJson(loginUser.getPerms()))
                .build();

        return chain.filter(exchange.mutate().request(build).build());
    }

    /**
     * 返回未授权信息
     */
    private Mono<Void> unauthorized(ServerHttpResponse response, String msg) {
        R<?> result = R.fail(ResultCode.UNAUTHORIZED.getCode(), msg);
        String json = JsonUtil.toJson(result);
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;
    }
}