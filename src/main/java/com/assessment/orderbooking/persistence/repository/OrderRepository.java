package com.assessment.orderbooking.persistence.repository;

import com.assessment.orderbooking.domain.OrderStatus;
import com.assessment.orderbooking.persistence.entity.OrderEntity;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @Query("select count(o) from OrderEntity o where o.trader.traderId = :traderId and o.status = :status")
    long countByTraderIdAndStatus(@Param("traderId") String traderId, @Param("status") OrderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrderEntity o join fetch o.trader where o.id = :id")
    Optional<OrderEntity> findByIdForUpdate(@Param("id") Long id);
}
