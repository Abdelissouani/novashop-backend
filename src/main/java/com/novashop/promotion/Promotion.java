package com.novashop.promotion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Un code promo. La promotion connaît ses conditions ; le calcul du montant est délégué à une stratégie. */
@Entity
@Table(name = "promotions")
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PromotionType type;

    @Column(name = "discount_value", nullable = false)
    private BigDecimal discountValue;

    @Column(name = "minimum_amount", nullable = false)
    private BigDecimal minimumAmount;

    @Column(nullable = false)
    private boolean active;

    protected Promotion() {
    }

    public Promotion(String code, String description, PromotionType type, BigDecimal discountValue,
                     BigDecimal minimumAmount, boolean active) {
        this.code = code;
        this.description = description;
        this.type = type;
        this.discountValue = discountValue;
        this.minimumAmount = minimumAmount;
        this.active = active;
    }

    public boolean reachesMinimum(BigDecimal subtotal) {
        return subtotal.compareTo(minimumAmount) >= 0;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public PromotionType getType() {
        return type;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public boolean isActive() {
        return active;
    }
}
