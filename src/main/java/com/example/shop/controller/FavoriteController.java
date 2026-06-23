package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.common.Result;
import com.example.shop.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/{productId}")
    public Result<?> add(@RequestHeader("Authorization") String token,
                         @PathVariable Long productId) {
        Long userId = jwtUtil.getUserId(token);
        return favoriteService.add(userId, productId);
    }

    @DeleteMapping("/{productId}")
    public Result<?> remove(@RequestHeader("Authorization") String token,
                            @PathVariable Long productId) {
        Long userId = jwtUtil.getUserId(token);
        return favoriteService.remove(userId, productId);
    }

    @GetMapping("/list")
    public Result<?> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token);
        return favoriteService.list(userId);
    }
}
