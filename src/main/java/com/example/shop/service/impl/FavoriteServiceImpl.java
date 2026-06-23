package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shop.common.Result;
import com.example.shop.entity.Favorite;
import com.example.shop.entity.Product;
import com.example.shop.mapper.FavoriteMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Result<?> add(Long userId, Long productId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("product_id", productId);
        Favorite existing = favoriteMapper.selectOne(queryWrapper);
        if (existing != null) {
            return Result.success();
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
        return Result.success();
    }

    @Override
    public Result<?> remove(Long userId, Long productId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("product_id", productId);
        favoriteMapper.delete(queryWrapper);
        return Result.success();
    }

    @Override
    public Result<?> list(Long userId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<Favorite> favorites = favoriteMapper.selectList(queryWrapper);

        // 批量查询关联商品，避免 N+1 问题
        Map<Long, Product> productMap = Collections.emptyMap();
        if (!favorites.isEmpty()) {
            List<Long> productIds = favorites.stream()
                    .map(Favorite::getProductId).collect(Collectors.toList());
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Favorite favorite : favorites) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", favorite.getId());
            map.put("userId", favorite.getUserId());
            map.put("productId", favorite.getProductId());
            map.put("createTime", favorite.getCreateTime());

            Product product = productMap.get(favorite.getProductId());
            if (product != null) {
                map.put("product", product);
            }
            resultList.add(map);
        }

        return Result.success(resultList);
    }
}
