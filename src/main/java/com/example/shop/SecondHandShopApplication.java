package com.example.shop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.shop.mapper")
public class SecondHandShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandShopApplication.class, args);
    }

}
