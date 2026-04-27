package com.assessment.orderbooking.api;

import com.assessment.orderbooking.api.dto.OrderActionResponse;
import com.assessment.orderbooking.api.dto.PlaceOrderRequest;
import com.assessment.orderbooking.persistence.entity.OrderEntity;
import com.assessment.orderbooking.service.OrderService;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderActionResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        OrderEntity order = orderService.placeOrder(
            request.traderId(),
            request.stock(),
            request.sector(),
            request.quantity(),
            request.side()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderActionResponse.from(order));
    }

    @PostMapping("/{orderId}/fill")
    public OrderActionResponse fillOrder(@PathVariable Long orderId) {
        return OrderActionResponse.from(orderService.fillOrder(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public OrderActionResponse cancelOrder(@PathVariable Long orderId) {
        return OrderActionResponse.from(orderService.cancelOrder(orderId));
    }
}
