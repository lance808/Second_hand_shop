package com.example.shop.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 忽略 Vite 前端 HMR 请求，避免后台日志报 NoResourceFoundException
 */
@RestController
public class ViteStubController {

    @RequestMapping({
        "/@vite/**",
        "/@fs/**",
        "/src/**",
        "/node_modules/**"
    })
    public String viteStub() {
        return "";
    }
}
