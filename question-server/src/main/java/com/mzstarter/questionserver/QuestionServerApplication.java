package com.mzstarter.questionserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.mzstarter.questionserver.mapper")
@ComponentScan(basePackages = {"com.mzstarter.questionserver", "com.mzstarter.common"})
public class QuestionServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuestionServerApplication.class, args);
    }
}
