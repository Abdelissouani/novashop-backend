package com.novashop.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "Le produit est obligatoire")
        Long productId,

        @Min(value = 1, message = "La quantité minimale est 1")
        @Max(value = 99, message = "La quantité maximale est 99")
        int quantity) {
}
