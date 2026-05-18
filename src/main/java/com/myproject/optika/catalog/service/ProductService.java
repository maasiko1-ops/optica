package com.myproject.optika.catalog.service;

import com.myproject.optika.catalog.dto.*;
import com.myproject.optika.catalog.entity.*;
import com.myproject.optika.catalog.repository.*;
import com.myproject.optika.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final StockRepository stockRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(
            String categorySlug, String brandSlug,
            BigDecimal minPrice, BigDecimal maxPrice,
            Boolean inStock, String query,
            String sort, int page, int size
    ) {
        Specification<Product> spec = ProductSpecification.build(
                categorySlug, brandSlug, minPrice, maxPrice, inStock, query);

        Sort sorting = switch (sort == null ? "newest" : sort) {
            case "price-asc"  -> Sort.by("price").ascending();
            case "price-desc" -> Sort.by("price").descending();
            case "popularity" -> Sort.by("badge").ascending().and(Sort.by("createdAt").descending());
            default           -> Sort.by("createdAt").descending();
        };

        Pageable pageable = PageRequest.of(page, Math.min(size, 60), sorting);
        return productRepository.findAll(spec, pageable).map(ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getBySlug(String slug) {
        Product product = productRepository.findDetailBySlug(slug)
                .orElseThrow(() -> new BusinessException("Товар не найден", HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));
        return ProductDetailResponse.from(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getByBadge(String badge, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        return productRepository.findByBadge(badge, pageable)
                .map(ProductResponse::from)
                .getContent();
    }

    @Transactional
    public ProductDetailResponse create(ProductCreateRequest req) {
        if (productRepository.existsBySlug(req.slug())) {
            throw new BusinessException("Товар с таким slug уже существует", HttpStatus.CONFLICT, "PRODUCT_SLUG_TAKEN");
        }

        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new BusinessException("Категория не найдена", HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND"));

        Product product = new Product();
        product.setName(req.name());
        product.setSlug(req.slug());
        product.setDescription(req.description());
        product.setCategory(category);
        product.setPrice(req.price());
        product.setDiscountPrice(req.discountPrice());
        product.setSku(req.sku());
        product.setBadge(req.badge());

        if (req.brandId() != null) {
            brandRepository.findById(req.brandId()).ifPresent(product::setBrand);
        }

        applyImages(product, req.imageUrls(), req.primaryImageUrl());
        applyAttributes(product, req.attributes());

        Product saved = productRepository.save(product);
        applyStock(saved, req.stockQuantity());

        return ProductDetailResponse.from(productRepository.findDetailBySlug(saved.getSlug()).orElseThrow());
    }

    @Transactional
    public ProductDetailResponse update(UUID id, ProductUpdateRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Товар не найден", HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));

        if (req.name()          != null) product.setName(req.name());
        if (req.description()   != null) product.setDescription(req.description());
        if (req.price()         != null) product.setPrice(req.price());
        if (req.discountPrice() != null) product.setDiscountPrice(req.discountPrice());
        if (req.sku()           != null) product.setSku(req.sku());
        if (req.badge()         != null) product.setBadge(req.badge());
        if (req.active()        != null) product.setActive(req.active());

        if (req.categoryId() != null) {
            categoryRepository.findById(req.categoryId()).ifPresent(product::setCategory);
        }
        if (req.brandId() != null) {
            brandRepository.findById(req.brandId()).ifPresent(product::setBrand);
        }
        if (req.imageUrls() != null) {
            product.getImages().clear();
            applyImages(product, req.imageUrls(), req.primaryImageUrl());
        }
        if (req.attributes() != null) {
            product.getAttributes().clear();
            applyAttributes(product, req.attributes());
        }
        if (req.stockQuantity() != null) {
            applyStock(product, req.stockQuantity());
        }

        return ProductDetailResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public boolean existsBySlug(String slug) {
        return productRepository.existsBySlug(slug);
    }

    @Transactional
    public void delete(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Товар не найден", HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));
        product.setActive(false);
        productRepository.save(product);
    }

    /* ── helpers ─────────────────────────────────────────────── */

    private void applyImages(Product product, List<String> urls, String primaryUrl) {
        if (urls == null) return;
        for (int i = 0; i < urls.size(); i++) {
            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setUrl(urls.get(i));
            img.setPrimary(urls.get(i).equals(primaryUrl) || (primaryUrl == null && i == 0));
            img.setSortOrder(i);
            product.getImages().add(img);
        }
    }

    private void applyAttributes(Product product, Map<String, String> attrs) {
        if (attrs == null) return;
        attrs.forEach((k, v) -> {
            ProductAttribute attr = new ProductAttribute();
            attr.setProduct(product);
            attr.setKey(k);
            attr.setValue(v);
            product.getAttributes().add(attr);
        });
    }

    private void applyStock(Product product, int quantity) {
        Stock stock = stockRepository.findByProductId(product.getId())
                .orElseGet(() -> { Stock s = new Stock(); s.setProduct(product); return s; });
        stock.setQuantity(quantity);
        stockRepository.save(stock);
    }
}
