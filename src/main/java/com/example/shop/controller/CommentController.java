package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.common.Result;
import com.example.shop.dto.CommentRequest;
import com.example.shop.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<?> add(@RequestHeader("Authorization") String token,
                         @Valid @RequestBody CommentRequest request) {
        Long userId = jwtUtil.getUserId(token);
        return commentService.add(userId, request);
    }

    @GetMapping("/product/{productId}")
    public Result<?> getByProduct(@PathVariable Long productId) {
        return commentService.getByProduct(productId);
    }
}
