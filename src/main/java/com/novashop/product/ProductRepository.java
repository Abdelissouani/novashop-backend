package com.novashop.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA : on écrit seulement l'INTERFACE, Spring génère l'implémentation au démarrage.
 *
 * <p>{@code JpaRepository<Product, Long>} fournit gratuitement : save, findById, findAll(Pageable), deleteById...
 * On ajoute ici une seule requête : la recherche avec filtres. La pagination et le tri (Pageable) sont
 * traduits automatiquement en {@code ORDER BY ... LIMIT ... OFFSET ...}.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where lower(p.name) like lower(concat('%', :search, '%'))
              and (:category is null or p.category = :category)
            """)
    Page<Product> search(@Param("search") String search,
                         @Param("category") Category category,
                         Pageable pageable);
}
