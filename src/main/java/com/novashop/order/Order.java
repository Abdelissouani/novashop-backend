package com.novashop.order;

import com.novashop.common.exception.BusinessException;
import com.novashop.product.Product;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Une commande et ses lignes. La commande calcule elle-même ses totaux et contrôle ses changements de statut :
 * on ne peut pas mettre un total ou un statut incohérent depuis l'extérieur.
 */
@Entity
@Table(name = "orders") // "order" est un mot réservé en SQL
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(nullable = false)
    private BigDecimal discount;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(name = "promo_code")
    private String promoCode;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;

    /**
     * Relation 1 commande → N lignes. cascade = ALL : sauvegarder la commande sauvegarde ses lignes.
     * orphanRemoval : retirer une ligne de la liste la supprime en base.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() {
    }

    public Order(String customerName, String customerEmail, String shippingAddress) {
        this.reference = "NS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
        this.status = OrderStatus.PENDING;
        this.subtotal = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.createdAt = Instant.now();
    }

    public void addLine(Product product, int quantity) {
        OrderLine line = new OrderLine(this, product, quantity);
        lines.add(line);
        subtotal = subtotal.add(line.getLineTotal());
        total = subtotal.subtract(discount);
    }

    public void applyDiscount(String promoCode, BigDecimal discount) {
        this.promoCode = promoCode;
        this.discount = discount;
        this.total = subtotal.subtract(discount);
    }

    public void changeStatus(OrderStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new BusinessException("Impossible de passer une commande de %s à %s".formatted(status, next));
        }
        status = next;
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Liste en lecture seule : on ajoute une ligne uniquement via addLine (qui met les totaux à jour). */
    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }
}
