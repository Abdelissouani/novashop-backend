package com.novashop.promotion;

import java.math.BigDecimal;

public record PromotionResponse(String code, String description, PromotionType type,
                                BigDecimal discountValue, BigDecimal minimumAmount) {

    public static PromotionResponse from(Promotion promotion) {
        return new PromotionResponse(promotion.getCode(), promotion.getDescription(), promotion.getType(),
                promotion.getDiscountValue(), promotion.getMinimumAmount());
    }
}
