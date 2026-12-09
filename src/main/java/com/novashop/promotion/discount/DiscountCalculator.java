package com.novashop.promotion.discount;

import com.novashop.promotion.Promotion;
import com.novashop.promotion.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DiscountCalculator {
    private final Map<PromotionType, DiscountStrategy> strategies;

    public DiscountCalculator(List<DiscountStrategy> strategies) {
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(DiscountStrategy::type, Function.identity()));
    }

    public BigDecimal calculate(Promotion promotion, BigDecimal subtotal) {
        DiscountStrategy strategy = strategies.get(promotion.getType());
        if (strategy == null) {
            throw new IllegalStateException("Aucune stratégie pour le type " + promotion.getType());
        }
        BigDecimal discount = strategy.calculate(subtotal, promotion.getDiscountValue());

        return discount.min(subtotal);
    }
}
