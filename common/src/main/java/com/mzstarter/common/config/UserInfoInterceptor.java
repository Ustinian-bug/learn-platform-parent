package com.mzstarter.common.config;

import com.mzstarter.common.constant.AuthConstant;
import com.mzstarter.common.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;  // 注意：改为 jakarta.servlet
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class UserInfoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader(AuthConstant.USER_ID_HEADER);
        if (userId != null && !userId.isEmpty()) {
            UserContext.setUserId(Long.parseLong(userId));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.remove();
    }
}