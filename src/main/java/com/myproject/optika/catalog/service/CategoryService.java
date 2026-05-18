package com.myproject.optika.catalog.service;

import com.myproject.optika.catalog.dto.CategoryResponse;
import com.myproject.optika.catalog.entity.Category;
import com.myproject.optika.catalog.repository.CategoryRepository;
import com.myproject.optika.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree() {
        return categoryRepository.findRootCategories().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("Категория не найдена", HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND"));
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse create(String name, String slug, String parentSlug, String imageUrl, int sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        category.setImageUrl(imageUrl);
        category.setSortOrder(sortOrder);

        if (parentSlug != null) {
            Category parent = categoryRepository.findBySlug(parentSlug)
                    .orElseThrow(() -> new BusinessException("Родительская категория не найдена", HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND"));
            category.setParent(parent);
        }

        return CategoryResponse.flat(categoryRepository.save(category));
    }
}
