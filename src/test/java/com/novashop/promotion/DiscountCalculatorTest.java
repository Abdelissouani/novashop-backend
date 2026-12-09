package com.novashop.promotion;

import com.novashop.promotion.discount.DiscountCalculator;
import com.novashop.promotion.discount.FixedAmountDiscountStrategy;
import com.novashop.promotion.discount.PercentageDiscountStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** On construit le calculateur à la main, comme Spring le ferait : en lui passant la liste des stratégies. */
class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator(
            List.of(new PercentageDiscountStrategy(), new FixedAmountDiscountStrategy()));

    @Test
    void usesTheStrategyMatchingThePromotionType() {
        Promotion tenPercent = promotion(PromotionType.PERCENTAGE, "10");
        Promotion fiftyOff = promotion(PromotionType.FIXED_AMOUNT, "50");

        assertThat(calculator.calculate(tenPercent, new BigDecimal("1000"))).isEqualByComparingTo("100");
        assertThat(calculator.calculate(fiftyOff, new BigDecimal("1000"))).isEqualByComparingTo("50");
    }

    @Test
    void discountNeverExceedsTheSubtotal() {
        Promotion fiftyOff = promotion(PromotionType.FIXED_AMOUNT, "50");

        assertThat(calculator.calculate(fiftyOff, new BigDecimal("30"))).isEqualByComparingTo("30");
    }

    private static Promotion promotion(PromotionType type, String value) {
        return new Promotion("TEST", "Test", type, new BigDecimal(value), BigDecimal.ZERO, true);
    }
}
