package com.wedding;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wedding.mapper")
public class WeddingPhotographyApplication {
    public static void main(String[] args) {
        SpringApplication.run(WeddingPhotographyApplication.class, args);
    }
}
