package com.assessment.orderbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.assessment.orderbooking.domain.OrderSide;
import com.assessment.orderbooking.domain.OrderStatus;
import com.assessment.orderbooking.exception.BusinessRuleViolationException;
import com.assessment.orderbooking.exception.InvalidOrderStateException;
import com.assessment.orderbooking.persistence.entity.OrderEntity;
import com.assessment.orderbooking.persistence.entity.PortfolioPositionEntity;
import com.assessment.orderbooking.persistence.entity.TraderEntity;
import com.assessment.orderbooking.persistence.repository.OrderRepository;
import com.assessment.orderbooking.persistence.repository.PortfolioPositionRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PortfolioPositionRepository portfolioPositionRepository;

    @Mock
    private TraderService traderService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldRejectFourthPendingOrder() {
        TraderEntity trader = new TraderEntity("T001");

        when(traderService.getOrCreateLocked("T001")).thenReturn(trader);
        when(orderRepository.countByTraderIdAndStatus("T001", OrderStatus.PENDING)).thenReturn(3L);

        assertThatThrownBy(() -> orderService.placeOrder("t001", "aapl", "tech", 10, OrderSide.BUY))
            .isInstanceOf(BusinessRuleViolationException.class)
            .hasMessage("Trader T001 already has 3 pending orders.");
    }

    @Test
    void shouldRejectSellWhenHoldingIsMissing() {
        TraderEntity trader = new TraderEntity("T001");

        when(traderService.getOrCreateLocked("T001")).thenReturn(trader);
        when(orderRepository.countByTraderIdAndStatus("T001", OrderStatus.PENDING)).thenReturn(0L);
        when(portfolioPositionRepository.findByTraderIdAndStockForUpdate("T001", "AAPL")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder("T001", "AAPL", "TECH", 10, OrderSide.SELL))
            .isInstanceOf(BusinessRuleViolationException.class)
            .hasMessage("Trader T001 does not hold any shares of AAPL.");
    }

    @Test
    void shouldFillBuyOrderAndCreatePosition() {
        TraderEntity trader = new TraderEntity("T001");
        ReflectionTestUtils.setField(trader, "id", 99L);

        OrderEntity order = new OrderEntity(trader, "AAPL", "TECH", 20, OrderSide.BUY, OrderStatus.PENDING);
        ReflectionTestUtils.setField(order, "id", 1L);

        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
        when(traderService.lockExisting(99L)).thenReturn(trader);
        when(portfolioPositionRepository.findByTraderIdAndStockForUpdate("T001", "AAPL")).thenReturn(Optional.empty());

        OrderEntity filled = orderService.fillOrder(1L);

        assertThat(filled.getStatus()).isEqualTo(OrderStatus.FILLED);
        verify(portfolioPositionRepository).save(argThat((PortfolioPositionEntity position) ->
            position.getTrader().getTraderId().equals("T001")
                && position.getStock().equals("AAPL")
                && position.getSector().equals("TECH")
                && position.getQuantity() == 20
        ));
    }

    @Test
    void shouldRejectCancellingNonPendingOrder() {
        TraderEntity trader = new TraderEntity("T001");
        OrderEntity order = new OrderEntity(trader, "AAPL", "TECH", 20, OrderSide.BUY, OrderStatus.FILLED);
        ReflectionTestUtils.setField(order, "id", 77L);

        when(orderRepository.findByIdForUpdate(77L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(77L))
            .isInstanceOf(InvalidOrderStateException.class)
            .hasMessage("Order 77 is FILLED and cannot be cancelled.");
    }
}
