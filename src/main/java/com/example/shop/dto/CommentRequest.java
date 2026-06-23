package com.example.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentRequest {
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    private Long orderId;
    @NotBlank(message = "评论内容不能为空")
    private String content;
    @NotNull(message = "评分不能为空")
    private Integer rating;
}
