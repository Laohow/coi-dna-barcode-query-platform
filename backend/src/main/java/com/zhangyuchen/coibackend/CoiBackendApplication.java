package com.zhangyuchen.coibackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.zhangyuchen.coibackend.mapper")
@SpringBootApplication
public class CoiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoiBackendApplication.class, args);
    }

}
