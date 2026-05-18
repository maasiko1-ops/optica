package com.myproject.optika.order.dto;

import com.myproject.optika.order.entity.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String name,
        BigDecimal price,
        BigDecimal discountPrice,
        int quantity,
        BigDecimal subtotal
) {
    public static OrderItemResponse from(OrderItem i) {
        return new OrderItemResponse(
                i.getProductId(),
                i.getNameSnapshot(),
                i.getPriceSnapshot(),
                i.getDiscountPriceSnapshot(),
                i.getQuantity(),
                i.getSubtotal()
        );
    }
}
