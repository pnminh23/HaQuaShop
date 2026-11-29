package vn.haqua.shop.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import vn.haqua.shop.dto.ProductFilter;
import vn.haqua.shop.entity.Product;
import vn.haqua.shop.enums.ProductStatus;
import vn.haqua.shop.util.SlugUtil;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> from(ProductFilter f, Collection<Long> hiddenCategoryIds) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(root.get("status").in(ProductStatus.ACTIVE, ProductStatus.OUT_OF_STOCK));
            p.add(cb.not(root.get("category").get("id").in(hiddenCategoryIds)));
            if (f.q() != null && !f.q().isBlank()) {
                p.add(nameMatches(root, cb, f.q()));
            }
            if (f.categories() != null && !f.categories().isEmpty()) {
                p.add(root.get("category").get("slug").in(f.categories()));
            }
            if (f.brands() != null && !f.brands().isEmpty()) {
                p.add(root.get("brand").in(f.brands()));
            }
            if (f.priceMin() != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("minPrice"), f.priceMin()));
            }
            if (f.priceMax() != null) {
                p.add(cb.lessThan(root.get("minPrice"), f.priceMax()));
            }
            if (f.minRating() != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("ratingAvg"), f.minRating()));
            }
            if (Boolean.TRUE.equals(f.onSale())) {
                p.add(cb.isTrue(root.get("onSale")));
            }
            if (Boolean.TRUE.equals(f.inStock())) {
                p.add(cb.greaterThan(root.get("totalStock"), 0));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    /**
     * Tên (không dấu, kèm thương hiệu) phải chứa đủ mọi từ khóa. Tách từ thay vì so cả chuỗi để tên có
     * khoảng trắng thừa (dữ liệu nhập) hoặc gõ khác thứ tự vẫn tìm ra.
     */
    public static Predicate nameMatches(Root<Product> root, CriteriaBuilder cb, String q) {
        return cb.and(Arrays.stream(SlugUtil.unaccent(q).split("[\\s\\p{Z}]+"))
                .filter(word -> !word.isEmpty())
                .map(word -> cb.like(root.get("nameUnaccent"), "%" + word + "%"))
                .toArray(Predicate[]::new));
    }

    public static Sort sort(String key) {
        return switch (key == null ? "popular" : key) {
            case "priceAsc" -> Sort.by("minPrice").ascending();
            case "priceDesc" -> Sort.by("minPrice").descending();
            case "rating" -> Sort.by("ratingAvg").descending().and(Sort.by("reviewCount").descending());
            case "newest" -> Sort.by("id").descending();
            default -> Sort.by("soldCount").descending().and(Sort.by("id").descending());
        };

    }
}
