package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.RegisterRequest;
import com.example.shop.entity.User;
import com.example.shop.common.Result;
import com.example.shop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token);
        return userService.getUserInfo(userId);
    }

    @PutMapping("/info")
    public Result<?> updateUserInfo(@RequestHeader("Authorization") String token,
                                     @RequestBody User user) {
        Long userId = jwtUtil.getUserId(token);
        return userService.updateUserInfo(userId, user);
    }

    @PutMapping("/password")
    public Result<?> changePassword(@RequestHeader("Authorization") String token,
                                     @RequestBody Map<String, String> body) {
        Long userId = jwtUtil.getUserId(token);
        return userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
    }
}
