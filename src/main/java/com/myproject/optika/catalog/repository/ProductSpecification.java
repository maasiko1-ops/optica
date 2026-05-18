package com.myproject.optika.catalog.repository;

import com.myproject.optika.catalog.entity.Product;
import com.myproject.optika.catalog.entity.Stock;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> build(
            String categorySlug,
            String brandSlug,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String query
    ) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("active")));

            if (categorySlug != null && !categorySlug.isBlank()) {
                predicates.add(cb.equal(root.get("category").get("slug"), categorySlug));
            }
            if (brandSlug != null && !brandSlug.isBlank()) {
                predicates.add(cb.equal(root.get("brand").get("slug"), brandSlug));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (query != null && !query.isBlank()) {
                String like = "%" + query.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }
            if (Boolean.TRUE.equals(inStock)) {
                Subquery<Integer> stockSub = cq.subquery(Integer.class);
                Root<Stock> stockRoot = stockSub.from(Stock.class);
                stockSub.select(stockRoot.get("quantity"))
                        .where(cb.equal(stockRoot.get("product"), root));
                predicates.add(cb.greaterThan(stockSub, 0));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
