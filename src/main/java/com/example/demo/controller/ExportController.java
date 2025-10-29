package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.model.ProductType;
import com.example.demo.repository.ProductRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.demo.specification.ProductSpecifications;
import org.springframework.data.jpa.domain.Specification;
// Librairie PDF
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ExportController {

    private final ProductRepository productRepository;

    /**
     * 🧾 Génère un fichier PDF contenant la liste des produits.
     * @param keyword mot-clé de recherche optionnel
     * @param productType type de produit optionnel
     */
    @GetMapping("/export/pdf")
    public void exportPdf(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ProductType productType,
            HttpServletResponse response) throws Exception {

        // 1️⃣ Préparer la réponse HTTP pour le téléchargement
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=produits.pdf");

        // 2️⃣ Récupérer la liste des produits selon les filtres
        List<Product> products = getFilteredProducts(keyword, productType);

        // 3️⃣ Créer le document PDF (orientation paysage)
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // 4️⃣ Titre du document
        document.add(new Paragraph("Liste des produits", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        document.add(new Paragraph(" ")); // saut de ligne

        // 5️⃣ Créer le tableau PDF (6 colonnes)
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        // En-têtes du tableau
        String[] headers = {"ID", "Type", "Marque", "Modèle", "Prix", "Année"};
        for (String h : headers) {
            PdfPCell headerCell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(headerCell);
        }

        // 6️⃣ Remplir le tableau avec les produits
        for (Product p : products) {
            table.addCell(p.getId().toString());
            table.addCell(p.getProductType().name());
            table.addCell(p.getBrand());
            table.addCell(p.getModel());
            table.addCell(String.valueOf(p.getPrice()));
            table.addCell(String.valueOf(p.getYear()));
        }

        // 7️⃣ Ajouter le tableau et fermer le document
        document.add(table);
        document.close();
    }

    /**
     * 🔍 Méthode utilitaire : récupère les produits filtrés selon les paramètres reçus
     */
    private List<Product> getFilteredProducts(String keyword, ProductType type) {
        Specification<Product> spec = ProductSpecifications.hasKeyword(keyword)
                .and(ProductSpecifications.hasType(type));
        List<Product> productPage = productRepository.findAll(spec);
        return productPage;
    }
}

