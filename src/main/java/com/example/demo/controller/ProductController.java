package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.model.ProductType;
import com.example.demo.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

   // @GetMapping("/")
//    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
//        // Crée un objet Pageable pour définir la page, la taille et l’ordre d’affichage
//        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
//
//        // Récupère une page de produits depuis la base de données
//        Page<Product> productPage = productRepository.findAll(pageable);
//
//        // Envoie la liste des produits à la vue (seulement les 10 de la page actuelle)
//        model.addAttribute("products", productPage.getContent());
//
//        // Envoie les infos nécessaires pour la pagination
//        model.addAttribute("currentPage", page); // numéro de la page actuelle
//        model.addAttribute("totalPages", productPage.getTotalPages()); // nombre total de pages
//
//        // Retourne la vue index.html
//        return "index";
//    }
    @GetMapping("/")
    public String index(
            @RequestParam(defaultValue = "0") int page,               // numéro de page
            @RequestParam(required = false) String keyword,           // mot-clé de recherche
            @RequestParam(required = false) ProductType productType,  // type de produit sélectionné
            Model model) {

        // 1️⃣ Création d’un objet Pageable pour gérer la pagination
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());

        Page<Product> productPage; // Variable pour stocker le résultat paginé

        // 2️⃣ Logique de filtrage combinée
        if (keyword != null && !keyword.trim().isEmpty() && productType != null) {
            // Cas 1 : recherche + type sélectionné
            productPage = productRepository.findByBrandContainingIgnoreCaseOrModelContainingIgnoreCaseAndProductType(
                    keyword, keyword, productType, pageable);
        } else if (productType != null) {
            // Cas 2 : uniquement filtrage par type
            productPage = productRepository.findByProductType(productType, pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            // Cas 3 : uniquement recherche
            productPage = productRepository.findByBrandContainingIgnoreCaseOrModelContainingIgnoreCase(
                    keyword, keyword,pageable);
        } else {
            // Cas 4 : aucun filtre (afficher tout)
            productPage = productRepository.findAll(pageable);
        }

        // 3️⃣ Envoi des données à la vue (Thymeleaf)
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", productType);
        model.addAttribute("types", ProductType.values()); // Liste des types pour le <select>

        return "index"; // Retourne vers index.html
    }



    @GetMapping("/product/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("types", ProductType.values());
        return "newProduct";
    }

    @PostMapping("/product")
    public String saveProduct(@Valid @ModelAttribute("product") Product product, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", ProductType.values());
            return "newProduct";
        }
        productRepository.save(product);
        return "redirect:/";
    }

    @GetMapping("/product/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit invalide : " + id));
        model.addAttribute("product", product);
        model.addAttribute("types", ProductType.values());
        return "editProduct";
    }

    @PostMapping("/product/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("product") Product product,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", ProductType.values());
            return "editProduct";
        }
        productRepository.save(product);
        return "redirect:/";
    }
    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id, Model model) {
        productRepository.deleteById(id);
        return "redirect:/";
    }

}

