package com.novashop.promotion;

/** Les types de remise. Chaque type est calculé par sa propre stratégie (voir le package discount). */
public enum PromotionType {
    /** discountValue = un pourcentage : 10 → -10 %. */
    PERCENTAGE,
    /** discountValue = un montant en MAD : 50 → -50 MAD. */
    FIXED_AMOUNT
}
