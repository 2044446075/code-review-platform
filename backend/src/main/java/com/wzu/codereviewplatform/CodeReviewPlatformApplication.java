package com.wzu.codereviewplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.wzu.codereviewplatform")
public class CodeReviewPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeReviewPlatformApplication.class, args);
    }
}
