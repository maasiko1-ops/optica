package com.myproject.optika.cart.dto;

import com.myproject.optika.cart.model.CartItem;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        String name,
        String imageUrl,
        BigDecimal price,
        BigDecimal discountPrice,
        int quantity,
        BigDecimal subtotal
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getProductId(),
                item.getNameSnapshot(),
                item.getImageUrlSnapshot(),
                item.getPriceSnapshot(),
                item.getDiscountPriceSnapshot(),
                item.getQuantity(),
                item.subtotal()
        );
    }
}
