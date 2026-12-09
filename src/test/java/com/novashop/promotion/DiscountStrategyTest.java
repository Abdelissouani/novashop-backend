package com.novashop.promotion;

import com.novashop.promotion.discount.FixedAmountDiscountStrategy;
import com.novashop.promotion.discount.PercentageDiscountStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DiscountStrategyTest {

    @Test
    void percentageStrategyTakesAPercentageOfTheSubtotal() {
        BigDecimal discount = new PercentageDiscountStrategy()
                .calculate(new BigDecimal("1589.00"), new BigDecimal("10"));

        assertThat(discount).isEqualByComparingTo("158.90");
    }

    @Test
    void percentageIsRoundedToTheCent() {
        BigDecimal discount = new PercentageDiscountStrategy()
                .calculate(new BigDecimal("99.99"), new BigDecimal("15"));

        assertThat(discount).isEqualByComparingTo("15.00"); // 14.9985 arrondi au centime
    }

    @Test
    void fixedAmountStrategyReturnsTheAmount() {
        BigDecimal discount = new FixedAmountDiscountStrategy()
                .calculate(new BigDecimal("800.00"), new BigDecimal("50"));

        assertThat(discount).isEqualByComparingTo("50");
    }
}
