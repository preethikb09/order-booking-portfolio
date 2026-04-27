package com.assessment.orderbooking.persistence.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(
    name = "traders",
    uniqueConstraints = @UniqueConstraint(name = "uk_traders_trader_id", columnNames = "trader_id")
)
public class TraderEntity extends BaseEntity {

    @Column(name = "trader_id", nullable = false, length = 32)
    private String traderId;

    protected TraderEntity() {
    }

    public TraderEntity(String traderId) {
        this.traderId = traderId;
    }

    public String getTraderId() {
        return traderId;
    }
}
