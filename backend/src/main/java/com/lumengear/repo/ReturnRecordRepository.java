package com.lumengear.repo;

import com.lumengear.domain.ReturnRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReturnRecordRepository extends JpaRepository<ReturnRecord, Long> {

    Optional<ReturnRecord> findByRequestId(Long requestId);
}
