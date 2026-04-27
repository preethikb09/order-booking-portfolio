package com.assessment.orderbooking.persistence.entity;

import com.assessment.orderbooking.domain.OrderSide;
import com.assessment.orderbooking.domain.OrderStatus;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.Index;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(
    name = "orders",
    indexes = {
        @Index(name = "idx_orders_trader_status", columnList = "trader_id,status")
    }
)
public class OrderEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trader_id", nullable = false, foreignKey = @ForeignKey(name = "fk_orders_trader"))
    private TraderEntity trader;

    @Column(nullable = false, length = 16)
    private String stock;

    @Column(nullable = false, length = 32)
    private String sector;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private OrderSide side;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OrderStatus status;

    protected OrderEntity() {
    }

    public OrderEntity(
        TraderEntity trader,
        String stock,
        String sector,
        int quantity,
        OrderSide side,
        OrderStatus status
    ) {
        this.trader = trader;
        this.stock = stock;
        this.sector = sector;
        this.quantity = quantity;
        this.side = side;
        this.status = status;
    }

    public TraderEntity getTrader() {
        return trader;
    }

    public String getStock() {
        return stock;
    }

    public String getSector() {
        return sector;
    }

    public int getQuantity() {
        return quantity;
    }

    public OrderSide getSide() {
        return side;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void markFilled() {
        this.status = OrderStatus.FILLED;
    }

    public void markCancelled() {
        this.status = OrderStatus.CANCELLED;
    }
}
