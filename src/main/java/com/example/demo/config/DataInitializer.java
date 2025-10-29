package com.example.demo.config;

import com.example.demo.model.*;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Year;
import java.util.Random;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initAdminUser();
        initProducts();
    }

    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(Role.ADMIN));
            userRepository.save(admin);
            System.out.println("✅ Utilisateur admin créé : username='admin', password='admin123'");
        } else {
            System.out.println("ℹ️  Utilisateur admin existe déjà.");
        }
    }

    private void initProducts() {
        if (productRepository.count() == 0) {
            Random random = new Random();
            ProductType[] types = ProductType.values();

            for (int i = 1; i <= 50; i++) {
                Product product = new Product();
                product.setProductType(types[random.nextInt(types.length)]);
                product.setBrand("Brand" + (random.nextInt(5) + 1)); // 5 marques fictives
                product.setModel("Model" + i);
                product.setPrice(BigDecimal.valueOf(200.0 + random.nextInt(1000))); // entre 200 et 1200
                product.setYear(2010 + random.nextInt(15)); // entre 2010 et 2024

                productRepository.save(product);
            }

            System.out.println("✅ 50 produits fictifs créés pour les tests de pagination !");
        } else {
            System.out.println("ℹ️ Produits déjà présents dans la base.");
        }
    }
}
