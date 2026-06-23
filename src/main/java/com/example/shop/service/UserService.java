package com.example.shop.service;

import com.example.shop.common.Result;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.RegisterRequest;
import com.example.shop.entity.User;

public interface UserService {
    Result<?> register(RegisterRequest request);
    Result<?> login(LoginRequest request);
    Result<?> getUserInfo(Long userId);
    Result<?> updateUserInfo(Long userId, User user);
    Result<?> changePassword(Long userId, String oldPassword, String newPassword);
}
