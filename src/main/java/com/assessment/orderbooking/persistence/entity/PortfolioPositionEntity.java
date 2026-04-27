package com.assessment.orderbooking.persistence.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.Index;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(
    name = "portfolio_positions",
    uniqueConstraints = @UniqueConstraint(name = "uk_positions_trader_stock", columnNames = {"trader_id", "stock"}),
    indexes = {
        @Index(name = "idx_positions_trader", columnList = "trader_id")
    }
)
public class PortfolioPositionEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trader_id", nullable = false, foreignKey = @ForeignKey(name = "fk_positions_trader"))
    private TraderEntity trader;

    @Column(nullable = false, length = 16)
    private String stock;

    @Column(nullable = false, length = 32)
    private String sector;

    @Column(nullable = false)
    private int quantity;

    protected PortfolioPositionEntity() {
    }

    public PortfolioPositionEntity(TraderEntity trader, String stock, String sector, int quantity) {
        this.trader = trader;
        this.stock = stock;
        this.sector = sector;
        this.quantity = quantity;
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

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public void subtractQuantity(int amount) {
        this.quantity -= amount;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }
}
