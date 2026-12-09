package com.novashop.order.dto;

import com.novashop.order.Order;
import com.novashop.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Version courte d'une commande pour la liste (sans les lignes : une seule requête SQL pour toute la page). */
public record OrderSummaryResponse(String reference, OrderStatus status, List<OrderStatus> nextStatuses,
                                   String customerName, BigDecimal total, Instant createdAt) {

    public static OrderSummaryResponse from(Order order) {
        return new OrderSummaryResponse(order.getReference(), order.getStatus(), order.getStatus().nextStatuses(),
                order.getCustomerName(), order.getTotal(), order.getCreatedAt());
    }
}
