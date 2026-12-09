package com.novashop.order;

import com.novashop.common.web.PageResponse;
import com.novashop.order.dto.ChangeStatusRequest;
import com.novashop.order.dto.CreateOrderRequest;
import com.novashop.order.dto.OrderResponse;
import com.novashop.order.dto.OrderSummaryResponse;
import com.novashop.order.dto.QuoteRequest;
import com.novashop.order.dto.QuoteResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * <pre>
 * POST  /api/orders/quote               → totaux du panier (avec code promo)
 * POST  /api/orders                     → 201, crée la commande
 * GET   /api/orders?page=0              → liste paginée, plus récentes d'abord
 * GET   /api/orders/{reference}
 * PATCH /api/orders/{reference}/status  → {"status": "SHIPPED"}
 * </pre>
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/quote")
    public QuoteResponse quote(@Valid @RequestBody QuoteRequest request) {
        return orderService.quote(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> findAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(orderService.findAll(pageable));
    }

    @GetMapping("/{reference}")
    public OrderResponse getByReference(@PathVariable String reference) {
        return orderService.getByReference(reference);
    }

    @PatchMapping("/{reference}/status")
    public OrderResponse changeStatus(@PathVariable String reference,
                                      @Valid @RequestBody ChangeStatusRequest request) {
        return orderService.changeStatus(reference, request.status());
    }
}
