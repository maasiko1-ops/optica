package com.myproject.optika.catalog.controller;

import com.myproject.optika.catalog.dto.*;
import com.myproject.optika.catalog.service.BrandService;
import com.myproject.optika.catalog.service.CategoryService;
import com.myproject.optika.catalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;

    /* ── Товары ─────────────────────────────────────────────── */

    @PostMapping("/products")
    public ResponseEntity<ProductDetailResponse> createProduct(@Valid @RequestBody ProductCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(req));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductDetailResponse> updateProduct(
            @PathVariable UUID id, @RequestBody ProductUpdateRequest req) {
        return ResponseEntity.ok(productService.update(id, req));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* ── Категории ───────────────────────────────────────────── */

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestParam String name,
            @RequestParam String slug,
            @RequestParam(required = false) String parentSlug,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(defaultValue = "0") int sortOrder
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.create(name, slug, parentSlug, imageUrl, sortOrder));
    }

    /* ── Бренды ──────────────────────────────────────────────── */

    @PostMapping("/brands")
    public ResponseEntity<BrandResponse> createBrand(
            @RequestParam String name,
            @RequestParam String slug,
            @RequestParam(required = false) String logoUrl
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(brandService.create(name, slug, logoUrl));
    }
}
