package com.mzstarter.noteserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.mzstarter.noteserver.mapper")
@ComponentScan(basePackages = {"com.mzstarter.noteserver", "com.mzstarter.common"})
public class NoteServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NoteServerApplication.class, args);
    }
}
