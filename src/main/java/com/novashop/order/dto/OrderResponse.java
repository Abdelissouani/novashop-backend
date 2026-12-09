package com.novashop.order.dto;

import com.novashop.order.Order;
import com.novashop.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Détail complet d'une commande, avec les statuts vers lesquels elle peut passer (pour afficher les boutons). */
public record OrderResponse(String reference, OrderStatus status, List<OrderStatus> nextStatuses,
                            String customerName, String customerEmail, String shippingAddress,
                            List<OrderLineResponse> lines, BigDecimal subtotal, BigDecimal discount,
                            BigDecimal total, String promoCode, Instant createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getReference(), order.getStatus(), order.getStatus().nextStatuses(),
                order.getCustomerName(), order.getCustomerEmail(), order.getShippingAddress(),
                order.getLines().stream().map(OrderLineResponse::from).toList(),
                order.getSubtotal(), order.getDiscount(), order.getTotal(), order.getPromoCode(),
                order.getCreatedAt());
    }
}
