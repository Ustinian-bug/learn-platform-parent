package com.mzstarter.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
@ComponentScan(basePackages = "com.mzstarter.common")
public class CommonAutoConfiguration {
    // 自动扫描 common 模块下的所有组件
    // 包括 JwtUtil、JsonUtil 等工具类
    
    // 配置 RestTemplate Bean
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
