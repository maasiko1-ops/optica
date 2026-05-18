package com.myproject.optika.catalog.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ProductUpdateRequest(
        String name,
        String description,
        UUID brandId,
        UUID categoryId,
        BigDecimal price,
        BigDecimal discountPrice,
        String sku,
        String badge,
        Boolean active,
        List<String> imageUrls,
        String primaryImageUrl,
        Map<String, String> attributes,
        Integer stockQuantity
) {}
