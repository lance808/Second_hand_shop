package com.example.shop.service;

import com.example.shop.common.Result;

public interface CartService {
    Result<?> add(Long userId, Long productId);
    Result<?> remove(Long userId, Long productId);
    Result<?> list(Long userId);
}
