package com.myproject.optika.catalog.repository;

import com.myproject.optika.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>,
        JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    @Query("""
            SELECT p FROM Product p
            LEFT JOIN FETCH p.brand
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.stock
            WHERE p.slug = :slug AND p.active = true
            """)
    Optional<Product> findDetailBySlug(@Param("slug") String slug);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.badge = :badge ORDER BY p.createdAt DESC")
    Page<Product> findByBadge(@Param("badge") String badge, Pageable pageable);
}
