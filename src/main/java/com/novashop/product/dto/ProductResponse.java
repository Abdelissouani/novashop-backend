package com.novashop.product.dto;

import com.novashop.product.Category;
import com.novashop.product.Product;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String description, Category category,
                              String categoryLabel, BigDecimal price, int stock) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getCategory(), product.getCategory().getLabel(), product.getPrice(), product.getStock());
    }
}
