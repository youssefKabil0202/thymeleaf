package com.example.demo.repository;
import com.example.demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.demo.model.ProductType;
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>,JpaSpecificationExecutor<Product> {
    // Recherche de tous les produits d’un type spécifique (avec pagination)
    Page<Product> findByProductType(ProductType productType, Pageable pageable);
    Page<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCase(
            String brand, String model, Pageable pageable);

    // Recherche combinée : marque OU modèle + type
    Page<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCaseAndProductType(
            String brand, String model, ProductType productType, Pageable pageable);

}

