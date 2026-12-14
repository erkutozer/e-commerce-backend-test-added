package com.erkutozer.dto;

import com.erkutozer.entity.Product;

import java.math.BigDecimal;

public record ProductResponseDto(
        Long id,
        String description,
        BigDecimal price,
        String title,
        String thumbnail,
        Integer stock
) {

    public static ProductResponseDto from(Product product){
        return new ProductResponseDto(
                product.getId(),
                product.getDescription(),
                product.getPrice(),
                product.getTitle(),
                product.getThumbnail(),
                product.getStock()
        );
    }
}
