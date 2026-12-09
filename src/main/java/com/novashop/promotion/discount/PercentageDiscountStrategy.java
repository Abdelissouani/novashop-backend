package com.novashop.promotion.discount;

import com.novashop.promotion.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** -X % du sous-total. {@code @Component} : Spring crée cette classe et l'enregistre comme bean. */
@Component
public class PercentageDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public PromotionType type() {
        return PromotionType.PERCENTAGE;
    }

    @Override
    public BigDecimal calculate(BigDecimal subtotal, BigDecimal discountValue) {
        return subtotal.multiply(discountValue).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
