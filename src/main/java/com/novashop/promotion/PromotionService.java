package com.novashop.promotion;

import com.novashop.common.exception.BusinessException;
import com.novashop.promotion.discount.DiscountCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Vérifie qu'un code promo est utilisable et calcule la remise correspondante. */
@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final DiscountCalculator discountCalculator;

    public PromotionService(PromotionRepository promotionRepository, DiscountCalculator discountCalculator) {
        this.promotionRepository = promotionRepository;
        this.discountCalculator = discountCalculator;
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> findActive() {
        return promotionRepository.findByActiveTrueOrderByCode().stream().map(PromotionResponse::from).toList();
    }

    /**
     * @return la remise en MAD, ou 0 si aucun code n'est fourni
     * @throws BusinessException si le code est inconnu, inactif, ou si le minimum d'achat n'est pas atteint
     */
    public BigDecimal calculateDiscount(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) {
            return BigDecimal.ZERO;
        }
        Promotion promotion = promotionRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException("Code promo inconnu : " + code.trim()));
        if (!promotion.isActive()) {
            throw new BusinessException("Le code promo " + promotion.getCode() + " n'est plus valable");
        }
        if (!promotion.reachesMinimum(subtotal)) {
            throw new BusinessException("Le code promo %s nécessite un minimum d'achat de %s MAD"
                    .formatted(promotion.getCode(), promotion.getMinimumAmount()));
        }
        return discountCalculator.calculate(promotion, subtotal);
    }
}
