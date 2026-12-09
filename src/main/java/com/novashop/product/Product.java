package com.novashop.product;

import com.novashop.common.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/**
 * Entité JPA : une instance = une ligne de la table {@code products}.
 *
 * <p>Pas de setters publics : on modifie un produit uniquement par des méthodes qui ont un sens métier
 * ({@link #decreaseStock}, {@link #update}). C'est l'encapsulation : la règle « le stock ne devient jamais
 * négatif » est écrite à un seul endroit, ici, et personne ne peut la contourner.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // l'id est généré par PostgreSQL
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING) // stocké en texte ("BOOKS") et non en numéro : lisible et robuste
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    /**
     * Verrouillage optimiste : Hibernate ajoute "WHERE version = ?" à chaque UPDATE.
     * Si deux commandes modifient le même produit en même temps, la seconde échoue au lieu d'écraser la première.
     */
    @Version
    private long version;

    /** Constructeur vide exigé par JPA (Hibernate l'utilise pour recréer l'objet depuis la base). */
    protected Product() {
    }

    public Product(String name, String description, Category category, BigDecimal price, int stock) {
        update(name, description, category, price, stock);
    }

    public void update(String name, String description, Category category, BigDecimal price, int stock) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public void decreaseStock(int quantity) {
        if (quantity > stock) {
            throw new InsufficientStockException(name, stock, quantity);
        }
        stock -= quantity;
    }

    public void increaseStock(int quantity) {
        stock += quantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
