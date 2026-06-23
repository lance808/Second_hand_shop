package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.Result;
import com.example.shop.dto.ProductRequest;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.exception.BusinessException;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<?> publish(Long sellerId, ProductRequest request) {
        Product product = new Product();
        BeanUtils.copyProperties(request, product);
        product.setSellerId(sellerId);
        product.setStatus(1);
        product.setViewCount(0);
        productMapper.insert(product);
        return Result.success();
    }

    @Override
    public Result<?> getList(Integer page, Integer size, String keyword, Integer categoryId, String sort) {
        Page<Product> pageParam = new Page<>(page, size);
        IPage<Product> pageResult = productMapper.selectPageWithQuery(pageParam, keyword, categoryId, sort);

        // 批量查询卖家用户，避免 N+1 问题
        Map<Long, User> userMap = Collections.emptyMap();
        if (!pageResult.getRecords().isEmpty()) {
            List<Long> sellerIds = pageResult.getRecords().stream()
                    .map(Product::getSellerId).collect(Collectors.toList());
            userMap = userMapper.selectBatchIds(sellerIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Product product : pageResult.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", product.getId());
            map.put("title", product.getTitle());
            map.put("description", product.getDescription());
            map.put("price", product.getPrice());
            map.put("originalPrice", product.getOriginalPrice());
            map.put("images", product.getImages());
            map.put("categoryId", product.getCategoryId());
            map.put("sellerId", product.getSellerId());
            map.put("status", product.getStatus());
            map.put("condition", product.getCondition());
            map.put("viewCount", product.getViewCount());
            map.put("createTime", product.getCreateTime());
            map.put("updateTime", product.getUpdateTime());

            User seller = userMap.get(product.getSellerId());
            if (seller != null) {
                map.put("sellerName", seller.getNickname());
                map.put("sellerAvatar", seller.getAvatar());
            }
            list.add(map);
        }

        return Result.success(Map.of("total", pageResult.getTotal(), "records", list));
    }

    @Override
    public Result<?> getDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在");
        }

        UpdateWrapper<Product> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("view_count", product.getViewCount() + 1);
        updateWrapper.set("update_time", LocalDateTime.now());
        productMapper.update(null, updateWrapper);

        Map<String, Object> map = new HashMap<>();
        map.put("id", product.getId());
        map.put("title", product.getTitle());
        map.put("description", product.getDescription());
        map.put("price", product.getPrice());
        map.put("originalPrice", product.getOriginalPrice());
        map.put("images", product.getImages());
        map.put("categoryId", product.getCategoryId());
        map.put("sellerId", product.getSellerId());
        map.put("status", product.getStatus());
        map.put("condition", product.getCondition());
        map.put("viewCount", product.getViewCount() + 1);
        map.put("createTime", product.getCreateTime());
        map.put("updateTime", product.getUpdateTime());

        User seller = userMapper.selectById(product.getSellerId());
        if (seller != null) {
            map.put("sellerName", seller.getNickname());
            map.put("sellerAvatar", seller.getAvatar());
        }

        return Result.success(map);
    }

    @Override
    public Result<?> updateProduct(Long userId, Long productId, ProductRequest request) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException("只能修改自己的商品");
        }

        UpdateWrapper<Product> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", productId);
        updateWrapper.set("title", request.getTitle());
        updateWrapper.set("description", request.getDescription());
        updateWrapper.set("price", request.getPrice());
        updateWrapper.set("original_price", request.getOriginalPrice());
        updateWrapper.set("images", request.getImages());
        updateWrapper.set("category_id", request.getCategoryId());
        updateWrapper.set("condition", request.getCondition());
        updateWrapper.set("update_time", LocalDateTime.now());
        productMapper.update(null, updateWrapper);

        return Result.success();
    }

    @Override
    public Result<?> deleteProduct(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException("只能删除自己的商品");
        }

        productMapper.deleteById(productId);
        return Result.success();
    }

    @Override
    public Result<?> getMyProducts(Long userId, Integer page, Integer size) {
        Page<Product> pageParam = new Page<>(page, size);
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seller_id", userId);
        queryWrapper.orderByDesc("create_time");
        Page<Product> pageResult = productMapper.selectPage(pageParam, queryWrapper);
        return Result.success(Map.of("total", pageResult.getTotal(), "records", pageResult.getRecords()));
    }

    @Override
    public Result<?> toggleStatus(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException("只能操作自己的商品");
        }
        int newStatus = product.getStatus() == 1 ? 0 : 1;
        UpdateWrapper<Product> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", productId);
        updateWrapper.set("status", newStatus);
        updateWrapper.set("update_time", LocalDateTime.now());
        productMapper.update(null, updateWrapper);
        return Result.success();
    }
}
