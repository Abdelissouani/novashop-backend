package com.novashop.product;

import com.novashop.common.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Test unitaire pur : pas de Spring, pas de base de données. Il s'exécute en quelques millisecondes. */
class ProductTest {

    private final Product product = new Product("Clean Code", "Livre", Category.BOOKS, new BigDecimal("390.00"), 5);

    @Test
    void decreaseStockRemovesTheQuantity() {
        product.decreaseStock(2);

        assertThat(product.getStock()).isEqualTo(3);
    }

    @Test
    void cannotSellMoreThanTheStock() {
        assertThatThrownBy(() -> product.decreaseStock(6))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("5 disponible(s), 6 demandé(s)");

        assertThat(product.getStock()).isEqualTo(5); // le stock n'a pas bougé
    }

    @Test
    void increaseStockAddsTheQuantity() {
        product.increaseStock(3);

        assertThat(product.getStock()).isEqualTo(8);
    }
}
