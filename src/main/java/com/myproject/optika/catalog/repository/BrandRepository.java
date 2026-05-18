package com.myproject.optika.catalog.repository;

import com.myproject.optika.catalog.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BrandRepository extends JpaRepository<Brand, UUID> {

    Optional<Brand> findBySlug(String slug);

    List<Brand> findByActiveTrueOrderByName();

    boolean existsBySlug(String slug);
}
