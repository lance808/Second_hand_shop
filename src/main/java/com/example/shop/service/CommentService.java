package com.example.shop.service;

import com.example.shop.common.Result;
import com.example.shop.dto.CommentRequest;

public interface CommentService {
    Result<?> add(Long userId, CommentRequest request);
    Result<?> getByProduct(Long productId);
}
