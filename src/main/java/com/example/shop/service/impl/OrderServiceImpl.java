package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.Result;
import com.example.shop.dto.OrderRequest;
import com.example.shop.entity.Order;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.exception.BusinessException;
import com.example.shop.mapper.OrderMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<?> create(Long buyerId, OrderRequest request) {
        Product product = productMapper.selectById(request.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }
        if (product.getStatus() != 1) {
            throw new BusinessException("商品已下架或已售");
        }

        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setProductId(product.getId());
        order.setAmount(product.getPrice());
        order.setStatus(0);
        orderMapper.insert(order);

        UpdateWrapper<Product> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", product.getId());
        updateWrapper.set("status", 2);
        productMapper.update(null, updateWrapper);

        return Result.success(order);
    }

    @Override
    public Result<?> getBuyOrders(Long userId, Integer page, Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_id", userId);
        queryWrapper.orderByDesc("create_time");
        Page<Order> pageResult = orderMapper.selectPage(pageParam, queryWrapper);

        // 批量查询关联数据，避免 N+1 问题
        Map<Long, Product> productMap = Collections.emptyMap();
        Map<Long, User> sellerMap = Collections.emptyMap();
        if (!pageResult.getRecords().isEmpty()) {
            List<Long> productIds = pageResult.getRecords().stream()
                    .map(Order::getProductId).collect(Collectors.toList());
            List<Long> sellerIds = pageResult.getRecords().stream()
                    .map(Order::getSellerId).collect(Collectors.toList());
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
            sellerMap = userMapper.selectBatchIds(sellerIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> { u.setPassword(null); return u; }));
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Order order : pageResult.getRecords()) {
            Map<String, Object> map = buildOrderMap(order);
            Product product = productMap.get(order.getProductId());
            if (product != null) {
                map.put("product", product);
            }
            User seller = sellerMap.get(order.getSellerId());
            if (seller != null) {
                map.put("seller", seller);
            }
            list.add(map);
        }

        return Result.success(Map.of("total", pageResult.getTotal(), "records", list));
    }

    @Override
    public Result<?> getSellOrders(Long userId, Integer page, Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seller_id", userId);
        queryWrapper.orderByDesc("create_time");
        Page<Order> pageResult = orderMapper.selectPage(pageParam, queryWrapper);

        // 批量查询关联数据，避免 N+1 问题
        Map<Long, Product> productMap = Collections.emptyMap();
        Map<Long, User> buyerMap = Collections.emptyMap();
        if (!pageResult.getRecords().isEmpty()) {
            List<Long> productIds = pageResult.getRecords().stream()
                    .map(Order::getProductId).collect(Collectors.toList());
            List<Long> buyerIds = pageResult.getRecords().stream()
                    .map(Order::getBuyerId).collect(Collectors.toList());
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
            buyerMap = userMapper.selectBatchIds(buyerIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> { u.setPassword(null); return u; }));
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Order order : pageResult.getRecords()) {
            Map<String, Object> map = buildOrderMap(order);
            Product product = productMap.get(order.getProductId());
            if (product != null) {
                map.put("product", product);
            }
            User buyer = buyerMap.get(order.getBuyerId());
            if (buyer != null) {
                map.put("buyer", buyer);
            }
            list.add(map);
        }

        return Result.success(Map.of("total", pageResult.getTotal(), "records", list));
    }

    @Override
    public Result<?> updateStatus(Long userId, Long orderId, Integer status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }

        boolean isBuyer = order.getBuyerId().equals(userId);
        boolean isSeller = order.getSellerId().equals(userId);

        if (isSeller && order.getStatus() == 1 && status == 2) {
            // 卖家：已付款→已发货
        } else if (isBuyer && order.getStatus() == 0 && status == 1) {
            // 买家：待付款→已付款
        } else if (isBuyer && order.getStatus() == 0 && status == 4) {
            // 买家：待付款→已取消，恢复商品为上架状态
            UpdateWrapper<Product> productUpdate = new UpdateWrapper<>();
            productUpdate.eq("id", order.getProductId());
            productUpdate.set("status", 1);
            productMapper.update(null, productUpdate);
        } else if (isBuyer && order.getStatus() == 2 && status == 3) {
            // 买家：已发货→已完成
        } else {
            throw new BusinessException("无效的状态变更");
        }

        UpdateWrapper<Order> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", orderId);
        updateWrapper.set("status", status);
        updateWrapper.set("update_time", LocalDateTime.now());
        orderMapper.update(null, updateWrapper);

        return Result.success();
    }

    private Map<String, Object> buildOrderMap(Order order) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNo", order.getOrderNo());
        map.put("buyerId", order.getBuyerId());
        map.put("sellerId", order.getSellerId());
        map.put("productId", order.getProductId());
        map.put("amount", order.getAmount());
        map.put("status", order.getStatus());
        map.put("createTime", order.getCreateTime());
        map.put("updateTime", order.getUpdateTime());
        return map;
    }
}
