package com.assessment.orderbooking.persistence.repository;

import com.assessment.orderbooking.persistence.entity.TraderEntity;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TraderRepository extends JpaRepository<TraderEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TraderEntity t where t.traderId = :traderId")
    Optional<TraderEntity> findByTraderIdForUpdate(@Param("traderId") String traderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TraderEntity t where t.id = :id")
    Optional<TraderEntity> findByIdForUpdate(@Param("id") Long id);
}
