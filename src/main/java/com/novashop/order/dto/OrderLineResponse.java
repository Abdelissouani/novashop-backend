package com.novashop.order.dto;

import com.novashop.order.OrderLine;

import java.math.BigDecimal;

public record OrderLineResponse(Long productId, String productName, BigDecimal unitPrice, int quantity,
                                BigDecimal lineTotal) {

    public static OrderLineResponse from(OrderLine line) {
        return new OrderLineResponse(line.getProduct().getId(), line.getProductName(), line.getUnitPrice(),
                line.getQuantity(), line.getLineTotal());
    }
}
