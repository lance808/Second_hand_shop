package com.example.shop.controller;

import com.example.shop.common.JwtUtil;
import com.example.shop.common.Result;
import com.example.shop.dto.ProductRequest;
import com.example.shop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Autowired
    private ProductService productService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<?> publish(@RequestHeader("Authorization") String token,
                             @Valid @RequestBody ProductRequest request) {
        return productService.publish(jwtUtil.getUserId(token), request);
    }

    @GetMapping("/list")
    public Result<?> getList(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer categoryId,
                             @RequestParam(required = false, defaultValue = "newest") String sort) {
        return productService.getList(page, size, keyword, categoryId, sort);
    }

    @GetMapping("/{id}")
    public Result<?> getDetail(@PathVariable Long id) {
        return productService.getDetail(id);
    }

    @PutMapping("/{id}")
    public Result<?> update(@RequestHeader("Authorization") String token,
                            @PathVariable Long id,
                            @Valid @RequestBody ProductRequest request) {
        return productService.updateProduct(jwtUtil.getUserId(token), id, request);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@RequestHeader("Authorization") String token,
                            @PathVariable Long id) {
        return productService.deleteProduct(jwtUtil.getUserId(token), id);
    }

    @GetMapping("/my")
    public Result<?> getMyProducts(@RequestHeader("Authorization") String token,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        return productService.getMyProducts(jwtUtil.getUserId(token), page, size);
    }

    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(@RequestHeader("Authorization") String token,
                                   @PathVariable Long id) {
        return productService.toggleStatus(jwtUtil.getUserId(token), id);
    }
}
