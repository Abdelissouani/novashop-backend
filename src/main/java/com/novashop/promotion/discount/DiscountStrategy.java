package com.novashop.promotion.discount;

import com.novashop.promotion.PromotionType;

import java.math.BigDecimal;

/**
 * Pattern Strategy : une interface, une implémentation par façon de calculer une remise.
 *
 * <p>C'est le cœur de la démonstration SOLID :
 * <ul>
 *   <li><b>O</b>pen/Closed : pour un nouveau type de remise, on AJOUTE une classe, on ne modifie rien d'existant ;</li>
 *   <li><b>L</b>iskov : toutes les implémentations respectent le même contrat, elles sont interchangeables ;</li>
 *   <li><b>I</b>nterface segregation : l'interface est minuscule, une implémentation n'a rien d'inutile à écrire ;</li>
 *   <li><b>D</b>ependency inversion : DiscountCalculator dépend de cette abstraction, pas des classes concrètes.</li>
 * </ul>
 */
public interface DiscountStrategy {

    /** Le type de promotion que cette stratégie sait calculer. */
    PromotionType type();

    /** Montant de la remise (jamais négatif) pour un sous-total donné. */
    BigDecimal calculate(BigDecimal subtotal, BigDecimal discountValue);
}
