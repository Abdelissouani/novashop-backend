package com.novashop.product.dto;

import com.novashop.product.Category;
import com.novashop.product.Product;

import java.math.BigDecimal;

/**
 * Ce que l'API renvoie pour un produit. On ne renvoie jamais l'entité JPA directement :
 * l'API ne doit pas changer à chaque modification de la base (et on ne veut pas exposer le champ version).
 */
public record ProductResponse(Long id, String name, String description, Category category,
                              String categoryLabel, BigDecimal price, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getCategory(), product.getCategory().getLabel(), product.getPrice(), product.getStock());
    }
}
