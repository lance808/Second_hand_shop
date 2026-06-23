package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shop.common.Result;
import com.example.shop.entity.CartItem;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Result<?> add(Long userId, Long productId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("product_id", productId);
        CartItem existing = cartMapper.selectOne(queryWrapper);
        if (existing != null) {
            return Result.success();
        }

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartMapper.insert(cartItem);
        return Result.success();
    }

    @Override
    public Result<?> remove(Long userId, Long productId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("product_id", productId);
        cartMapper.delete(queryWrapper);
        return Result.success();
    }

    @Override
    public Result<?> list(Long userId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<CartItem> cartItems = cartMapper.selectList(queryWrapper);

        // 批量查询关联商品，避免 N+1 问题
        Map<Long, Product> productMap = Collections.emptyMap();
        if (!cartItems.isEmpty()) {
            List<Long> productIds = cartItems.stream()
                    .map(CartItem::getProductId).collect(Collectors.toList());
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", cartItem.getId());
            map.put("userId", cartItem.getUserId());
            map.put("productId", cartItem.getProductId());
            map.put("createTime", cartItem.getCreateTime());

            Product product = productMap.get(cartItem.getProductId());
            if (product != null) {
                map.put("product", product);
            }
            resultList.add(map);
        }

        return Result.success(resultList);
    }
}
