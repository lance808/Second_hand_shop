package com.example.shop.service;

import com.example.shop.common.Result;
import com.example.shop.dto.ProductRequest;

public interface ProductService {
    Result<?> publish(Long sellerId, ProductRequest request);
    Result<?> getList(Integer page, Integer size, String keyword, Integer categoryId, String sort);
    Result<?> getDetail(Long id);
    Result<?> updateProduct(Long userId, Long productId, ProductRequest request);
    Result<?> deleteProduct(Long userId, Long productId);
    Result<?> getMyProducts(Long userId, Integer page, Integer size);
    Result<?> toggleStatus(Long userId, Long productId);
}
