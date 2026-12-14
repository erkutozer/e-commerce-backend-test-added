package com.erkutozer.dto;


import com.erkutozer.entity.OrderItem;
import jakarta.validation.constraints.*;

public record OrderItemRequestDto (
        @Positive
        @NotNull
        Long productId,

        @NotNull
        @Min(1)
        @Max(50)
        Integer quantity
) {

    public static OrderItemRequestDto from(OrderItem orderItem){
        return new OrderItemRequestDto(
                orderItem.getProduct().getId(),
                orderItem.getQuantity()
        );
    }
}
