package com.lumengear.service;

import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.DamageRecord;
import com.lumengear.domain.OverdueReminder;
import com.lumengear.domain.ReturnRecord;
import com.lumengear.domain.Role;
import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.BorrowSummary;
import com.lumengear.dto.ApiModels.CheckoutView;
import com.lumengear.dto.ApiModels.ReturnView;
import com.lumengear.repo.AccessoryCheckRepository;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.CheckoutRecordRepository;
import com.lumengear.repo.DamageRecordRepository;
import com.lumengear.repo.OverdueReminderRepository;
import com.lumengear.repo.ReturnRecordRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.security.UserPrincipal;
import com.lumengear.support.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowQueryService {

    private final BorrowRequestRepository requests;
    private final CheckoutRecordRepository checkouts;
    private final ReturnRecordRepository returns;
    private final AccessoryCheckRepository accessoryChecks;
    private final OverdueReminderRepository reminders;
    private final DamageRecordRepository damages;
    private final ViewMapper views;

    public BorrowQueryService(
            BorrowRequestRepository requests,
            CheckoutRecordRepository checkouts,
            ReturnRecordRepository returns,
            AccessoryCheckRepository accessoryChecks,
            OverdueReminderRepository reminders,
            DamageRecordRepository damages,
            ViewMapper views) {
        this.requests = requests;
        this.checkouts = checkouts;
        this.returns = returns;
        this.accessoryChecks = accessoryChecks;
        this.reminders = reminders;
        this.damages = damages;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public List<BorrowSummary> list() {
        UserPrincipal current = CurrentUser.require();
        List<BorrowRequest> rows = current.getRole() == Role.BORROWER
                ? requests.findDetailedByBorrower(current.getId())
                : requests.findAllDetailed();
        return rows.stream().map(views::summary).toList();
    }

    @Transactional(readOnly = true)
    public BorrowDetail get(Long id) {
        return detail(loadVisible(id));
    }

    @Transactional(readOnly = true)
    public BorrowDetail detailOf(Long id) {
        BorrowRequest request = requests.findDetailedById(id)
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        return detail(request);
    }

    private BorrowRequest loadVisible(Long id) {
        BorrowRequest request = requests.findDetailedById(id)
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        UserPrincipal current = CurrentUser.require();
        if (current.getRole() == Role.BORROWER && !request.getBorrower().getId().equals(current.getId())) {
            throw BusinessException.forbidden("只能查看自己的借用记录");
        }
        return request;
    }

    private BorrowDetail detail(BorrowRequest request) {
        CheckoutRecord checkout = checkouts.findByRequestId(request.getId()).orElse(null);
        CheckoutView checkoutView = null;
        if (checkout != null) {
            checkoutView = views.checkout(checkout, accessoryChecks.findByCheckoutIdOrderByIdAsc(checkout.getId()));
        }
        ReturnRecord returnRecord = returns.findByRequestId(request.getId()).orElse(null);
        ReturnView returnView = null;
        if (returnRecord != null) {
            returnView = views.returnRecord(returnRecord, accessoryChecks.findByReturnRecordIdOrderByIdAsc(returnRecord.getId()));
        }
        List<OverdueReminder> reminderRows = reminders.findByRequestId(request.getId()).stream().toList();
        List<DamageRecord> damageRows = damages.findByRequestIdOrderByCreatedAtAsc(request.getId());
        return views.detail(
                request,
                checkoutView,
                returnView,
                reminderRows.stream().map(views::reminder).toList(),
                damageRows.stream().map(views::damage).toList());
    }
}
