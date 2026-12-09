package com.novashop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record QuoteRequest(
        @NotEmpty(message = "Le panier est vide")
        List<@Valid OrderItemRequest> items,

        String promoCode) {
}
