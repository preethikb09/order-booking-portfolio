package com.assessment.orderbooking.api.dto;

import com.assessment.orderbooking.domain.OrderSide;
import com.assessment.orderbooking.domain.OrderStatus;
import com.assessment.orderbooking.persistence.entity.OrderEntity;

public record OrderActionResponse(
    Long orderId,
    String traderId,
    String stock,
    String sector,
    int quantity,
    OrderSide side,
    OrderStatus status
) {

    public static OrderActionResponse from(OrderEntity order) {
        return new OrderActionResponse(
            order.getId(),
            order.getTrader().getTraderId(),
            order.getStock(),
            order.getSector(),
            order.getQuantity(),
            order.getSide(),
            order.getStatus()
        );
    }
}
