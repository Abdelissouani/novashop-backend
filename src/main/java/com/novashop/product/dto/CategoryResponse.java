package com.novashop.product.dto;

import com.novashop.product.Category;

public record CategoryResponse(String code, String label) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.name(), category.getLabel());
    }
}
