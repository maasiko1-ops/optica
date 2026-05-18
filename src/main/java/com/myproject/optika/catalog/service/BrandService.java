package com.myproject.optika.catalog.service;

import com.myproject.optika.catalog.dto.BrandResponse;
import com.myproject.optika.catalog.entity.Brand;
import com.myproject.optika.catalog.repository.BrandRepository;
import com.myproject.optika.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;

    @Transactional(readOnly = true)
    public List<BrandResponse> getAll() {
        return brandRepository.findByActiveTrueOrderByName().stream()
                .map(BrandResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse getBySlug(String slug) {
        Brand brand = brandRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("Бренд не найден", HttpStatus.NOT_FOUND, "BRAND_NOT_FOUND"));
        return BrandResponse.from(brand);
    }

    @Transactional
    public BrandResponse create(String name, String slug, String logoUrl) {
        if (brandRepository.existsBySlug(slug)) {
            throw new BusinessException("Бренд с таким slug уже существует", HttpStatus.CONFLICT, "BRAND_SLUG_TAKEN");
        }
        Brand brand = new Brand();
        brand.setName(name);
        brand.setSlug(slug);
        brand.setLogoUrl(logoUrl);
        return BrandResponse.from(brandRepository.save(brand));
    }
}
