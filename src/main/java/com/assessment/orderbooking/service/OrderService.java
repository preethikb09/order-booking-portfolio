package com.assessment.orderbooking.service;

import com.assessment.orderbooking.domain.OrderSide;
import com.assessment.orderbooking.domain.OrderStatus;
import com.assessment.orderbooking.exception.BusinessRuleViolationException;
import com.assessment.orderbooking.exception.InvalidOrderStateException;
import com.assessment.orderbooking.exception.ResourceNotFoundException;
import com.assessment.orderbooking.persistence.entity.OrderEntity;
import com.assessment.orderbooking.persistence.entity.PortfolioPositionEntity;
import com.assessment.orderbooking.persistence.entity.TraderEntity;
import com.assessment.orderbooking.persistence.repository.OrderRepository;
import com.assessment.orderbooking.persistence.repository.PortfolioPositionRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final int MAX_PENDING_ORDERS = 3;

    private final OrderRepository orderRepository;
    private final PortfolioPositionRepository portfolioPositionRepository;
    private final TraderService traderService;

    public OrderService(
        OrderRepository orderRepository,
        PortfolioPositionRepository portfolioPositionRepository,
        TraderService traderService
    ) {
        this.orderRepository = orderRepository;
        this.portfolioPositionRepository = portfolioPositionRepository;
        this.traderService = traderService;
    }

    @Transactional
    public OrderEntity placeOrder(String traderId, String stock, String sector, int quantity, OrderSide side) {
        String normalizedTraderId = normalize(traderId);
        String normalizedStock = normalize(stock);
        String normalizedSector = normalize(sector);

        TraderEntity trader = traderService.getOrCreateLocked(normalizedTraderId);
        long pendingOrders = orderRepository.countByTraderIdAndStatus(normalizedTraderId, OrderStatus.PENDING);
        if (pendingOrders >= MAX_PENDING_ORDERS) {
            throw new BusinessRuleViolationException(
                "Trader %s already has %d pending orders."
                    .formatted(normalizedTraderId, MAX_PENDING_ORDERS)
            );
        }

        if (side == OrderSide.SELL) {
            PortfolioPositionEntity position = portfolioPositionRepository
                .findByTraderIdAndStockForUpdate(normalizedTraderId, normalizedStock)
                .orElseThrow(() -> new BusinessRuleViolationException(
                    "Trader %s does not hold any shares of %s."
                        .formatted(normalizedTraderId, normalizedStock)
                ));

            if (position.getQuantity() < quantity) {
                throw new BusinessRuleViolationException(
                    "Trader %s does not have enough %s shares to sell %d units."
                        .formatted(normalizedTraderId, normalizedStock, quantity)
                );
            }
        }

        OrderEntity order = new OrderEntity(
            trader,
            normalizedStock,
            normalizedSector,
            quantity,
            side,
            OrderStatus.PENDING
        );
        return orderRepository.save(order);
    }

    @Transactional
    public OrderEntity fillOrder(Long orderId) {
        OrderEntity order = loadOrderForUpdate(orderId);
        ensurePending(order, "filled");
        traderService.lockExisting(order.getTrader().getId());

        if (order.getSide() == OrderSide.BUY) {
            PortfolioPositionEntity position = portfolioPositionRepository
                .findByTraderIdAndStockForUpdate(order.getTrader().getTraderId(), order.getStock())
                .orElse(null);

            if (position == null) {
                portfolioPositionRepository.save(new PortfolioPositionEntity(
                    order.getTrader(),
                    order.getStock(),
                    order.getSector(),
                    order.getQuantity()
                ));
            } else {
                position.addQuantity(order.getQuantity());
                position.setSector(order.getSector());
            }
        } else {
            PortfolioPositionEntity position = portfolioPositionRepository
                .findByTraderIdAndStockForUpdate(order.getTrader().getTraderId(), order.getStock())
                .orElseThrow(() -> new IllegalStateException(
                    "Holding for %s disappeared while filling order %d."
                        .formatted(order.getStock(), orderId)
                ));

            if (position.getQuantity() < order.getQuantity()) {
                throw new BusinessRuleViolationException(
                    "Trader %s no longer has enough %s shares to fill order %d."
                        .formatted(order.getTrader().getTraderId(), order.getStock(), orderId)
                );
            }

            position.subtractQuantity(order.getQuantity());
            if (position.getQuantity() == 0) {
                portfolioPositionRepository.delete(position);
            }
        }

        order.markFilled();
        return order;
    }

    @Transactional
    public OrderEntity cancelOrder(Long orderId) {
        OrderEntity order = loadOrderForUpdate(orderId);
        ensurePending(order, "cancelled");
        traderService.lockExisting(order.getTrader().getId());
        order.markCancelled();
        return order;
    }

    private OrderEntity loadOrderForUpdate(Long orderId) {
        return orderRepository.findByIdForUpdate(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order %d was not found.".formatted(orderId)));
    }

    private void ensurePending(OrderEntity order, String action) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException(
                "Order %d is %s and cannot be %s."
                    .formatted(order.getId(), order.getStatus(), action)
            );
        }
    }

    private String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
