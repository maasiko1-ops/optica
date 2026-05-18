package com.myproject.optika.catalog.dto;

import com.myproject.optika.catalog.entity.Category;

import java.util.List;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String slug,
        String imageUrl,
        int sortOrder,
        List<CategoryResponse> children
) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(
                c.getId(), c.getName(), c.getSlug(), c.getImageUrl(), c.getSortOrder(),
                c.getChildren().stream()
                        .filter(Category::isActive)
                        .sorted((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()))
                        .map(CategoryResponse::from)
                        .toList()
        );
    }

    public static CategoryResponse flat(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getImageUrl(), c.getSortOrder(), List.of());
    }
}
