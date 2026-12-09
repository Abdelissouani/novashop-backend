package com.novashop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Demande de devis : le panier et un éventuel code promo, pour afficher les totaux avant de commander. */
public record QuoteRequest(
        @NotEmpty(message = "Le panier est vide")
        List<@Valid OrderItemRequest> items,

        String promoCode) {
}
