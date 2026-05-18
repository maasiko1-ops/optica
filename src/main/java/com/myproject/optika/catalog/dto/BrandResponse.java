package com.myproject.optika.catalog.dto;

import com.myproject.optika.catalog.entity.Brand;

import java.util.UUID;

public record BrandResponse(UUID id, String name, String slug, String logoUrl) {
    public static BrandResponse from(Brand b) {
        return new BrandResponse(b.getId(), b.getName(), b.getSlug(), b.getLogoUrl());
    }
}
