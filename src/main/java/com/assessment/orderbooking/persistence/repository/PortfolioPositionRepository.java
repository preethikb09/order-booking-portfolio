package com.assessment.orderbooking.persistence.repository;

import com.assessment.orderbooking.persistence.entity.PortfolioPositionEntity;
import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PortfolioPositionRepository extends JpaRepository<PortfolioPositionEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "select p from PortfolioPositionEntity p " +
        "join fetch p.trader t " +
        "where t.traderId = :traderId and p.stock = :stock"
    )
    Optional<PortfolioPositionEntity> findByTraderIdAndStockForUpdate(
        @Param("traderId") String traderId,
        @Param("stock") String stock
    );

    @Query(
        "select p from PortfolioPositionEntity p " +
        "join fetch p.trader t " +
        "where t.traderId = :traderId and p.quantity > 0 " +
        "order by p.stock asc"
    )
    List<PortfolioPositionEntity> findActiveByTraderId(@Param("traderId") String traderId);

    @Query(
        "select p.stock from PortfolioPositionEntity p " +
        "where p.trader.traderId = :traderId and p.quantity > 0 " +
        "order by p.stock asc"
    )
    List<String> findHeldStocksByTraderId(@Param("traderId") String traderId);
}
