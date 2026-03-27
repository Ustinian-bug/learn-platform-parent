package com.mzstarter.common.config;

import com.mzstarter.common.constant.CommonConstant;
import com.mzstarter.common.context.UserContext;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(name = "feign.Client")
public class FeignConfig {
    @Bean
    public RequestInterceptor requestInterceptor() {
        return template -> {
            Long userId = UserContext.getUserId();
            if (userId != null) {
                template.header(CommonConstant.USER_ID, userId.toString());
            }
            template.header(CommonConstant.FROM, CommonConstant.FEIGN);
        };
    }
}