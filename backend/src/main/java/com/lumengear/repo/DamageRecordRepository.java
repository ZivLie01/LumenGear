package com.lumengear.repo;

import com.lumengear.domain.DamageRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DamageRecordRepository extends JpaRepository<DamageRecord, Long> {

    List<DamageRecord> findByRequestIdOrderByCreatedAtAsc(Long requestId);

    List<DamageRecord> findAllByOrderByCreatedAtDesc();

    long countByRequestId(Long requestId);
}
