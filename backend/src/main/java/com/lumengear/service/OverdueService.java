package com.lumengear.service;

import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.OverdueReminder;
import com.lumengear.domain.ReminderStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.Role;
import com.lumengear.dto.ApiModels.ReminderView;
import com.lumengear.repo.CheckoutRecordRepository;
import com.lumengear.repo.OverdueReminderRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.security.UserPrincipal;
import com.lumengear.support.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OverdueService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CheckoutRecordRepository checkouts;
    private final OverdueReminderRepository reminders;
    private final ViewMapper views;

    public OverdueService(CheckoutRecordRepository checkouts, OverdueReminderRepository reminders, ViewMapper views) {
        this.checkouts = checkouts;
        this.reminders = reminders;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public List<ReminderView> list() {
        UserPrincipal current = CurrentUser.require();
        List<OverdueReminder> rows = current.getRole() == Role.BORROWER
                ? reminders.findByBorrowerIdOrderByRemindedAtDesc(current.getId())
                : reminders.findAllByOrderByRemindedAtDesc();
        return rows.stream().map(views::reminder).toList();
    }

    @Transactional
    public int scan() {
        List<CheckoutRecord> due = checkouts.findOverdue(
                List.of(RequestStatus.CHECKED_OUT, RequestStatus.OVERDUE),
                LocalDateTime.now());
        int created = 0;
        for (CheckoutRecord checkout : due) {
            BorrowRequest request = checkout.getRequest();
            if (request.getStatus() == RequestStatus.CHECKED_OUT) {
                request.setStatus(RequestStatus.OVERDUE);
            }
            if (reminders.findByRequestId(request.getId()).isEmpty()) {
                OverdueReminder reminder = new OverdueReminder();
                reminder.setRequest(request);
                reminder.setBorrower(request.getBorrower());
                reminder.setGearItem(checkout.getGearItem());
                reminder.setDueAt(checkout.getDueAt());
                reminder.setRemindedAt(LocalDateTime.now());
                reminder.setStatus(ReminderStatus.OPEN);
                reminder.setMessage("器材「" + checkout.getGearItem().getName() + "」（"
                        + checkout.getGearItem().getAssetCode() + "）已超过应还时间 "
                        + checkout.getDueAt().format(FORMAT) + "，请尽快归还。");
                reminders.save(reminder);
                created++;
            }
        }
        return created;
    }

    @Transactional
    public ReminderView acknowledge(Long id) {
        OverdueReminder reminder = reminders.findById(id)
                .orElseThrow(() -> BusinessException.notFound("提醒不存在"));
        UserPrincipal current = CurrentUser.require();
        if (current.getRole() == Role.BORROWER && !reminder.getBorrower().getId().equals(current.getId())) {
            throw BusinessException.forbidden("只能确认自己的提醒");
        }
        reminder.setStatus(ReminderStatus.ACKNOWLEDGED);
        return views.reminder(reminder);
    }
}
