package com.novashop.order;

import com.novashop.common.exception.ResourceNotFoundException;
import com.novashop.order.dto.CreateOrderRequest;
import com.novashop.order.dto.OrderItemRequest;
import com.novashop.order.dto.OrderResponse;
import com.novashop.order.dto.OrderSummaryResponse;
import com.novashop.order.dto.QuoteRequest;
import com.novashop.order.dto.QuoteResponse;
import com.novashop.product.Product;
import com.novashop.product.ProductService;
import com.novashop.promotion.PromotionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Passage et suivi des commandes.
 *
 * <p>Single Responsibility : ce service orchestre ; il ne calcule pas les remises (PromotionService)
 * et ne gère pas la règle du stock (Product.decreaseStock).
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final PromotionService promotionService;

    public OrderService(OrderRepository orderRepository, ProductService productService,
                        PromotionService promotionService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.promotionService = promotionService;
    }

    /** Calcule les totaux d'un panier sans rien enregistrer (affichage du panier). */
    @Transactional(readOnly = true)
    public QuoteResponse quote(QuoteRequest request) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest item : request.items()) {
            Product product = productService.findEntity(item.productId());
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        BigDecimal discount = promotionService.calculateDiscount(request.promoCode(), subtotal);
        return new QuoteResponse(subtotal, discount, subtotal.subtract(discount), normalize(request.promoCode()));
    }

    /**
     * Passe une commande. {@code @Transactional} : TOUT réussit ou RIEN n'est enregistré.
     * Si le 3e produit manque de stock, le stock des 2 premiers n'est pas décrémenté (rollback).
     */
    @Transactional
    public OrderResponse placeOrder(CreateOrderRequest request) {
        Order order = new Order(request.customerName().trim(), request.customerEmail().trim(),
                request.shippingAddress().trim());

        for (OrderItemRequest item : request.items()) {
            Product product = productService.findEntity(item.productId());
            product.decreaseStock(item.quantity()); // lève InsufficientStockException → rollback
            order.addLine(product, item.quantity());
        }

        BigDecimal discount = promotionService.calculateDiscount(request.promoCode(), order.getSubtotal());
        order.applyDiscount(normalize(request.promoCode()), discount);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderSummaryResponse> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable).map(OrderSummaryResponse::from);
    }

    @Transactional(readOnly = true)
    public OrderResponse getByReference(String reference) {
        return OrderResponse.from(findEntity(reference));
    }

    /** Change le statut. Une commande annulée rend ses articles au stock. */
    @Transactional
    public OrderResponse changeStatus(String reference, OrderStatus next) {
        Order order = findEntity(reference);
        order.changeStatus(next);
        if (next == OrderStatus.CANCELLED) {
            order.getLines().forEach(line -> line.getProduct().increaseStock(line.getQuantity()));
        }
        return OrderResponse.from(order);
    }

    private Order findEntity(String reference) {
        return orderRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + reference));
    }

    private static String normalize(String promoCode) {
        return promoCode == null || promoCode.isBlank() ? null : promoCode.trim().toUpperCase();
    }
}
