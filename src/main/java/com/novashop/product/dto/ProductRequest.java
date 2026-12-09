package com.novashop.product.dto;

import com.novashop.product.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Corps de requête pour créer ou modifier un produit (DTO = Data Transfer Object).
 * Les annotations de validation sont vérifiées par Spring grâce à {@code @Valid} dans le contrôleur :
 * si une règle échoue, le contrôleur n'est même pas appelé et le client reçoit un 400.
 */
public record ProductRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "150 caractères maximum")
        String name,

        @Size(max = 1000, message = "1000 caractères maximum")
        String description,

        @NotNull(message = "La catégorie est obligatoire")
        Category category,

        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être positif")
        BigDecimal price,

        @PositiveOrZero(message = "Le stock ne peut pas être négatif")
        int stock) {
}
