package com.myproject.optika.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ProductCreateRequest(
        @NotBlank String name,
        @NotBlank String slug,
        String description,
        UUID brandId,
        @NotNull UUID categoryId,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        BigDecimal discountPrice,
        String sku,
        String badge,
        List<String> imageUrls,
        String primaryImageUrl,
        Map<String, String> attributes,
        int stockQuantity
) {}
