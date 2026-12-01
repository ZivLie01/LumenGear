package com.lumengear.service;

import com.lumengear.domain.GearStatus;
import com.lumengear.domain.ReminderStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.dto.ApiModels.StatsView;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.DamageRecordRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.OverdueReminderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final GearItemRepository gearItems;
    private final BorrowRequestRepository requests;
    private final OverdueReminderRepository reminders;
    private final DamageRecordRepository damages;

    public StatsService(
            GearItemRepository gearItems,
            BorrowRequestRepository requests,
            OverdueReminderRepository reminders,
            DamageRecordRepository damages) {
        this.gearItems = gearItems;
        this.requests = requests;
        this.reminders = reminders;
        this.damages = damages;
    }

    @Transactional(readOnly = true)
    public StatsView overview() {
        Map<String, Long> gearByStatus = new LinkedHashMap<>();
        for (GearStatus status : GearStatus.values()) {
            gearByStatus.put(status.name(), gearItems.countByStatus(status));
        }
        Map<RequestStatus, Long> counted = new EnumMap<>(RequestStatus.class);
        for (Object[] row : requests.countGroupByStatus()) {
            counted.put((RequestStatus) row[0], (Long) row[1]);
        }
        Map<String, Long> requestByStatus = new LinkedHashMap<>();
        for (RequestStatus status : RequestStatus.values()) {
            requestByStatus.put(status.name(), counted.getOrDefault(status, 0L));
        }
        long active = requests.countByStatusIn(List.of(RequestStatus.CHECKED_OUT, RequestStatus.OVERDUE));
        return new StatsView(
                gearItems.count(),
                gearByStatus,
                requestByStatus,
                active,
                requests.countByStatus(RequestStatus.OVERDUE),
                requests.countByStatus(RequestStatus.PENDING),
                reminders.countByStatus(ReminderStatus.OPEN),
                damages.count());
    }
}
