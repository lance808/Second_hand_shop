package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.common.Result;
import com.example.shop.dto.OrderRequest;
import com.example.shop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<?> create(@RequestHeader("Authorization") String token,
                            @Valid @RequestBody OrderRequest request) {
        Long userId = jwtUtil.getUserId(token);
        return orderService.create(userId, request);
    }

    @GetMapping("/list")
    public Result<?> getBuyOrders(@RequestHeader("Authorization") String token,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        Long userId = jwtUtil.getUserId(token);
        return orderService.getBuyOrders(userId, page, size);
    }

    @GetMapping("/sold")
    public Result<?> getSellOrders(@RequestHeader("Authorization") String token,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        Long userId = jwtUtil.getUserId(token);
        return orderService.getSellOrders(userId, page, size);
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@RequestHeader("Authorization") String token,
                                  @PathVariable Long id,
                                  @RequestBody Map<String, Integer> body) {
        Long userId = jwtUtil.getUserId(token);
        Integer status = body.get("status");
        return orderService.updateStatus(userId, id, status);
    }
}
