package com.example.demo.specification;
import com.example.demo.model.Product;
import com.example.demo.model.ProductType;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {

    // 🔍 Recherche par mot-clé (marque ou modèle)
    public static Specification<Product> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return null;
            }
            String like = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("brand")), like),
                    cb.like(cb.lower(root.get("model")), like)
            );
        };
    }

    // 🖥️ Filtrage par type de produit
    public static Specification<Product> hasType(ProductType type) {
        return (root, query, cb) -> {
            if (type == null) {
                return null;
            }
            return cb.equal(root.get("productType"), type);
        };
    }

    // 💰 Prix minimum
    public static Specification<Product> hasMinPrice(Double minPrice) {
        return (root, query, cb) -> {
            if (minPrice == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("price"), minPrice);
        };
    }

    // 💰 Prix maximum
    public static Specification<Product> hasMaxPrice(Double maxPrice) {
        return (root, query, cb) -> {
            if (maxPrice == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("price"), maxPrice);
        };
    }
}
