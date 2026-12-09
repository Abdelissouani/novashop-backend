package com.novashop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "100 caractères maximum")
        String customerName,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String customerEmail,

        @NotBlank(message = "L'adresse est obligatoire")
        @Size(max = 255, message = "255 caractères maximum")
        String shippingAddress,

        @NotEmpty(message = "Le panier est vide")
        List<@Valid OrderItemRequest> items,

        String promoCode) {
}
