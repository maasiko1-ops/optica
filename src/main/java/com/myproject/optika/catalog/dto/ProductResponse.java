package com.myproject.optika.catalog.dto;

import com.myproject.optika.catalog.entity.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String slug,
        String brandName,
        String categorySlug,
        BigDecimal price,
        BigDecimal discountPrice,
        String primaryImageUrl,
        String badge,
        boolean inStock,
        int stockQuantity
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getBrand() != null ? p.getBrand().getName() : null,
                p.getCategory().getSlug(),
                p.getPrice(),
                p.getDiscountPrice(),
                p.getPrimaryImageUrl(),
                p.getBadge(),
                p.getStockQuantity() > 0,
                p.getStockQuantity()
        );
    }
}
