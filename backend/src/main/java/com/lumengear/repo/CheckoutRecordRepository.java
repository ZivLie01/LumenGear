package com.lumengear.repo;

import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CheckoutRecordRepository extends JpaRepository<CheckoutRecord, Long> {

    Optional<CheckoutRecord> findByRequestId(Long requestId);

    @Query("""
            select c from CheckoutRecord c
            join fetch c.request r
            join fetch r.borrower
            join fetch c.gearItem
            where r.status in :statuses and c.dueAt < :now
            """)
    List<CheckoutRecord> findOverdue(@Param("statuses") Collection<RequestStatus> statuses, @Param("now") LocalDateTime now);
}
