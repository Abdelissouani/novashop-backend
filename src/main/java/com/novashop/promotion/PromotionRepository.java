package com.novashop.promotion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Requêtes dérivées du nom de la méthode : Spring Data lit le nom et génère le SQL.
 * {@code findByCodeIgnoreCase} → {@code WHERE upper(code) = upper(?)}.
 */
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByCodeIgnoreCase(String code);

    List<Promotion> findByActiveTrueOrderByCode();
}
