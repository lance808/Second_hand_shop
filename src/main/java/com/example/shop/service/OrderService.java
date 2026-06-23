package com.example.shop.service;

import com.example.shop.common.Result;
import com.example.shop.dto.OrderRequest;

public interface OrderService {
    Result<?> create(Long buyerId, OrderRequest request);
    Result<?> getBuyOrders(Long userId, Integer page, Integer size);
    Result<?> getSellOrders(Long userId, Integer page, Integer size);
    Result<?> updateStatus(Long userId, Long orderId, Integer status);
}
