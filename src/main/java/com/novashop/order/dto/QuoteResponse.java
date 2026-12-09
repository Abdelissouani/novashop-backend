package com.novashop.order.dto;

import java.math.BigDecimal;

public record QuoteResponse(BigDecimal subtotal, BigDecimal discount, BigDecimal total, String promoCode) {
}
