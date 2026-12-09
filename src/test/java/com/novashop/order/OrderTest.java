package com.novashop.order;

import com.novashop.common.exception.BusinessException;
import com.novashop.product.Category;
import com.novashop.product.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private final Product casque = new Product("Casque", null, Category.ELECTRONICS, new BigDecimal("899.00"), 10);
    private final Product livre = new Product("Clean Code", null, Category.BOOKS, new BigDecimal("390.00"), 10);

    @Test
    void newOrderIsPendingWithAReference() {
        Order order = new Order("Sara", "sara@example.com", "Casablanca");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getReference()).startsWith("NS-").hasSize(11);
    }

    @Test
    void totalsAreComputedFromTheLinesAndTheDiscount() {
        Order order = new Order("Sara", "sara@example.com", "Casablanca");
        order.addLine(casque, 1);
        order.addLine(livre, 2);
        order.applyDiscount("MOINS50", new BigDecimal("50"));

        assertThat(order.getSubtotal()).isEqualByComparingTo("1679.00"); // 899 + 2 × 390
        assertThat(order.getTotal()).isEqualByComparingTo("1629.00");
        assertThat(order.getLines()).hasSize(2);
        assertThat(order.getLines().get(1).getUnitPrice()).isEqualByComparingTo("390.00");
    }

    @Test
    void forbiddenStatusChangeIsRejected() {
        Order order = new Order("Sara", "sara@example.com", "Casablanca");

        assertThatThrownBy(() -> order.changeStatus(OrderStatus.DELIVERED))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Impossible de passer une commande de PENDING à DELIVERED");
    }
}
