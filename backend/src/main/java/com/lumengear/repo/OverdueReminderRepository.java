package com.lumengear.repo;

import com.lumengear.domain.OverdueReminder;
import com.lumengear.domain.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OverdueReminderRepository extends JpaRepository<OverdueReminder, Long> {

    Optional<OverdueReminder> findByRequestId(Long requestId);

    List<OverdueReminder> findByBorrowerIdOrderByRemindedAtDesc(Long borrowerId);

    List<OverdueReminder> findAllByOrderByRemindedAtDesc();

    List<OverdueReminder> findByRequestIdAndStatus(Long requestId, ReminderStatus status);

    long countByStatus(ReminderStatus status);
}
