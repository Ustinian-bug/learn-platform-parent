package com.mzstarter.feignapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Configuration
@EnableFeignClients(basePackages = "com.mzstarter.feignapi")
public class FeignApiConfig {
}