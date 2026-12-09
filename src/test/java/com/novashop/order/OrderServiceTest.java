package com.novashop.order;

import com.novashop.common.exception.InsufficientStockException;
import com.novashop.order.dto.CreateOrderRequest;
import com.novashop.order.dto.OrderItemRequest;
import com.novashop.order.dto.OrderResponse;
import com.novashop.product.Category;
import com.novashop.product.Product;
import com.novashop.product.ProductService;
import com.novashop.promotion.PromotionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste la logique d'OrderService sans base de données : les dépendances sont des mocks.
 * C'est possible grâce à l'inversion de dépendances : le service reçoit ses dépendances par le constructeur.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @Mock
    private PromotionService promotionService;

    @InjectMocks
    private OrderService orderService;

    private final Product livre = new Product("Clean Code", null, Category.BOOKS, new BigDecimal("390.00"), 5);

    @Test
    void placingAnOrderDecreasesStockAppliesPromoAndSaves() {
        when(productService.findEntity(15L)).thenReturn(livre);
        when(promotionService.calculateDiscount("bienvenue10", new BigDecimal("780.00")))
                .thenReturn(new BigDecimal("78.00"));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.placeOrder(request(15L, 2, "bienvenue10"));

        assertThat(livre.getStock()).isEqualTo(3);
        assertThat(response.total()).isEqualByComparingTo("702.00");
        assertThat(response.promoCode()).isEqualTo("BIENVENUE10");
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void insufficientStockStopsEverythingAndNothingIsSaved() {
        when(productService.findEntity(15L)).thenReturn(livre);

        assertThatThrownBy(() -> orderService.placeOrder(request(15L, 6, null)))
                .isInstanceOf(InsufficientStockException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancellingAnOrderGivesTheStockBack() {
        Order order = new Order("Sara", "sara@example.com", "Casablanca");
        livre.decreaseStock(2);
        order.addLine(livre, 2);
        when(orderRepository.findByReference(order.getReference())).thenReturn(Optional.of(order));

        orderService.changeStatus(order.getReference(), OrderStatus.CANCELLED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(livre.getStock()).isEqualTo(5);
    }

    private static CreateOrderRequest request(long productId, int quantity, String promoCode) {
        return new CreateOrderRequest("Sara Test", "sara@example.com", "12 rue des Tests, Casablanca",
                List.of(new OrderItemRequest(productId, quantity)), promoCode);
    }
}
