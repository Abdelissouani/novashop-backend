package com.novashop.promotion.discount;

import com.novashop.promotion.Promotion;
import com.novashop.promotion.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Choisit la bonne stratégie pour une promotion et calcule la remise.
 *
 * <p><b>Injection d'une liste</b> : Spring injecte TOUS les beans qui implémentent DiscountStrategy.
 * Ajouter une nouvelle stratégie annotée {@code @Component} suffit : cette classe ne change pas.
 * On range les stratégies dans une Map (type → stratégie) pour les retrouver directement, sans if/else ni switch.
 */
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
        // Une remise ne peut pas dépasser le montant du panier : le total ne devient jamais négatif.
        return discount.min(subtotal);
    }
}
