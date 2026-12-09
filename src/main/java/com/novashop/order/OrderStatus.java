package com.novashop.order;

import java.util.List;

/**
 * Cycle de vie d'une commande :
 * <pre>
 * PENDING ──► CONFIRMED ──► SHIPPED ──► DELIVERED
 *    │            │
 *    └────────────┴──► CANCELLED
 * </pre>
 * Les transitions autorisées sont écrites à un seul endroit : ici.
 */
public enum OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED;

    public List<OrderStatus> nextStatuses() {
        return switch (this) {
            case PENDING -> List.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> List.of(SHIPPED, CANCELLED);
            case SHIPPED -> List.of(DELIVERED);
            case DELIVERED, CANCELLED -> List.of();
        };
    }

    public boolean canTransitionTo(OrderStatus next) {
        return nextStatuses().contains(next);
    }
}
