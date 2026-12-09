package com.novashop.promotion;

import com.novashop.common.exception.BusinessException;
import com.novashop.promotion.discount.DiscountCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Test unitaire avec Mockito : le repository et le calculateur sont des faux objets dont on décide le comportement.
 * {@code @InjectMocks} crée le PromotionService en lui passant les mocks par son constructeur.
 */
@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private DiscountCalculator discountCalculator;

    @InjectMocks
    private PromotionService promotionService;

    private final Promotion moins50 = new Promotion("MOINS50", "50 MAD dès 500", PromotionType.FIXED_AMOUNT,
            new BigDecimal("50"), new BigDecimal("500"), true);

    @Test
    void noCodeMeansNoDiscount() {
        assertThat(promotionService.calculateDiscount(null, new BigDecimal("100"))).isEqualByComparingTo("0");
        assertThat(promotionService.calculateDiscount("  ", new BigDecimal("100"))).isEqualByComparingTo("0");
        verifyNoInteractions(promotionRepository);
    }

    @Test
    void validCodeIsDelegatedToTheCalculator() {
        when(promotionRepository.findByCodeIgnoreCase("MOINS50")).thenReturn(Optional.of(moins50));
        when(discountCalculator.calculate(moins50, new BigDecimal("800"))).thenReturn(new BigDecimal("50"));

        assertThat(promotionService.calculateDiscount(" MOINS50 ", new BigDecimal("800")))
                .isEqualByComparingTo("50");
    }

    @Test
    void unknownCodeIsRejected() {
        when(promotionRepository.findByCodeIgnoreCase("FAUX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> promotionService.calculateDiscount("FAUX", new BigDecimal("800")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Code promo inconnu : FAUX");
    }

    @Test
    void minimumAmountMustBeReached() {
        when(promotionRepository.findByCodeIgnoreCase("MOINS50")).thenReturn(Optional.of(moins50));

        assertThatThrownBy(() -> promotionService.calculateDiscount("MOINS50", new BigDecimal("499.99")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("minimum d'achat de 500 MAD");
        verifyNoInteractions(discountCalculator);
    }

    @Test
    void inactiveCodeIsRejected() {
        Promotion expired = new Promotion("ETE2024", "Terminée", PromotionType.PERCENTAGE,
                new BigDecimal("30"), BigDecimal.ZERO, false);
        when(promotionRepository.findByCodeIgnoreCase("ETE2024")).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> promotionService.calculateDiscount("ETE2024", new BigDecimal("800")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("n'est plus valable");
    }
}
