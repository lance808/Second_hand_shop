package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shop.common.Result;
import com.example.shop.dto.CommentRequest;
import com.example.shop.entity.Comment;
import com.example.shop.entity.User;
import com.example.shop.mapper.CommentMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<?> add(Long userId, CommentRequest request) {
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setProductId(request.getProductId());
        comment.setOrderId(request.getOrderId());
        comment.setContent(request.getContent());
        comment.setRating(request.getRating());
        commentMapper.insert(comment);
        return Result.success();
    }

    @Override
    public Result<?> getByProduct(Long productId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("product_id", productId);
        queryWrapper.orderByDesc("create_time");
        List<Comment> comments = commentMapper.selectList(queryWrapper);

        // 批量查询用户，避免 N+1 问题
        Map<Long, User> userMap = Collections.emptyMap();
        if (!comments.isEmpty()) {
            List<Long> userIds = comments.stream()
                    .map(Comment::getUserId).collect(Collectors.toList());
            userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Comment comment : comments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", comment.getId());
            map.put("userId", comment.getUserId());
            map.put("productId", comment.getProductId());
            map.put("orderId", comment.getOrderId());
            map.put("content", comment.getContent());
            map.put("rating", comment.getRating());
            map.put("createTime", comment.getCreateTime());

            User user = userMap.get(comment.getUserId());
            if (user != null) {
                map.put("userName", user.getUsername());
            }
            resultList.add(map);
        }

        return Result.success(resultList);
    }
}
