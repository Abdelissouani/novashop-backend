package com.novashop.promotion.discount;

import com.novashop.promotion.PromotionType;

import java.math.BigDecimal;

public interface DiscountStrategy {
    PromotionType type();

    BigDecimal calculate(BigDecimal subtotal, BigDecimal discountValue);
}
