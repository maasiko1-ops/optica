package com.myproject.optika.catalog.dto;

import com.myproject.optika.catalog.entity.Product;
import com.myproject.optika.catalog.entity.ProductAttribute;
import com.myproject.optika.catalog.entity.ProductImage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record ProductDetailResponse(
        UUID id,
        String name,
        String slug,
        String description,
        BrandResponse brand,
        CategoryResponse category,
        BigDecimal price,
        BigDecimal discountPrice,
        String sku,
        String badge,
        List<String> imageUrls,
        String primaryImageUrl,
        Map<String, String> attributes,
        boolean inStock,
        int stockQuantity,
        String metaTitle,
        String metaDescription
) {
    public static ProductDetailResponse from(Product p) {
        List<ProductImage> sorted = p.getImages().stream()
                .sorted((a, b) -> Boolean.compare(b.isPrimary(), a.isPrimary()))
                .toList();

        Map<String, String> attrs = p.getAttributes().stream()
                .collect(Collectors.toMap(ProductAttribute::getKey, ProductAttribute::getValue,
                        (a, b) -> a));

        return new ProductDetailResponse(
                p.getId(), p.getName(), p.getSlug(), p.getDescription(),
                p.getBrand() != null ? BrandResponse.from(p.getBrand()) : null,
                CategoryResponse.flat(p.getCategory()),
                p.getPrice(), p.getDiscountPrice(), p.getSku(), p.getBadge(),
                sorted.stream().map(ProductImage::getUrl).toList(),
                p.getPrimaryImageUrl(),
                attrs,
                p.getStockQuantity() > 0,
                p.getStockQuantity(),
                p.getMetaTitle(), p.getMetaDescription()
        );
    }
}
