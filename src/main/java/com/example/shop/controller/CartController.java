package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.common.Result;
import com.example.shop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    @Autowired
    private CartService cartService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/{productId}")
    public Result<?> add(@RequestHeader("Authorization") String token,
                         @PathVariable Long productId) {
        Long userId = jwtUtil.getUserId(token);
        return cartService.add(userId, productId);
    }

    @DeleteMapping("/{productId}")
    public Result<?> remove(@RequestHeader("Authorization") String token,
                            @PathVariable Long productId) {
        Long userId = jwtUtil.getUserId(token);
        return cartService.remove(userId, productId);
    }

    @GetMapping("/list")
    public Result<?> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token);
        return cartService.list(userId);
    }
}
