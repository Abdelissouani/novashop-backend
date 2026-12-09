package com.novashop.promotion.discount;

import com.novashop.promotion.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** -X MAD sur le total. */
@Component
public class FixedAmountDiscountStrategy implements DiscountStrategy {

    @Override
    public PromotionType type() {
        return PromotionType.FIXED_AMOUNT;
    }

    @Override
    public BigDecimal calculate(BigDecimal subtotal, BigDecimal discountValue) {
        return discountValue;
    }
}
