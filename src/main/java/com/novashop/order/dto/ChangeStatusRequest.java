package com.novashop.order.dto;

import com.novashop.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull(message = "Le statut est obligatoire") OrderStatus status) {
}
