package com.mzstarter.feignapi.config;

import com.mzstarter.common.constant.AuthConstant;
import com.mzstarter.common.context.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignGlobalConfig {

    @Bean
    public RequestInterceptor feignRequestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 透传 userId
                Long userId = UserContext.getUserId();
                if (userId != null) {
                    template.header(AuthConstant.USER_ID_HEADER, userId.toString());
                }
            }
        };
    }
}