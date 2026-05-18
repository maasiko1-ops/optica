package com.myproject.optika.catalog.controller;

import com.myproject.optika.catalog.dto.ProductDetailResponse;
import com.myproject.optika.catalog.dto.ProductResponse;
import com.myproject.optika.catalog.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                productService.search(category, brand, minPrice, maxPrice, inStock, q, sort, page, size));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ProductDetailResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getBySlug(slug));
    }

    @GetMapping("/badge/{badge}")
    public ResponseEntity<List<ProductResponse>> getByBadge(
            @PathVariable String badge,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(productService.getByBadge(badge, limit));
    }
}
