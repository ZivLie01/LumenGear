package com.lumengear.service;

import com.lumengear.domain.AccessoryCheck;
import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckPhase;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.DamageRecord;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.ItemCondition;
import com.lumengear.domain.ReminderStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.ReturnRecord;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.OperationPreview;
import com.lumengear.dto.ApiModels.ReturnRequest;
import com.lumengear.repo.AccessoryCheckRepository;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.CheckoutRecordRepository;
import com.lumengear.repo.DamageRecordRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.OverdueReminderRepository;
import com.lumengear.repo.ReturnRecordRepository;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.support.BusinessException;
import com.lumengear.support.QrPayloads;
import com.lumengear.support.Texts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class ReturnService {

    private static final Set<RequestStatus> OUT = EnumSet.of(RequestStatus.CHECKED_OUT, RequestStatus.OVERDUE);

    private final GearItemRepository gearItems;
    private final BorrowRequestRepository requests;
    private final CheckoutRecordRepository checkouts;
    private final ReturnRecordRepository returns;
    private final AccessoryCheckRepository accessoryChecks;
    private final DamageRecordRepository damages;
    private final OverdueReminderRepository reminders;
    private final UserAccountRepository users;
    private final BorrowQueryService query;
    private final ViewMapper views;

    public ReturnService(
            GearItemRepository gearItems,
            BorrowRequestRepository requests,
            CheckoutRecordRepository checkouts,
            ReturnRecordRepository returns,
            AccessoryCheckRepository accessoryChecks,
            DamageRecordRepository damages,
            OverdueReminderRepository reminders,
            UserAccountRepository users,
            BorrowQueryService query,
            ViewMapper views) {
        this.gearItems = gearItems;
        this.requests = requests;
        this.checkouts = checkouts;
        this.returns = returns;
        this.accessoryChecks = accessoryChecks;
        this.damages = damages;
        this.reminders = reminders;
        this.users = users;
        this.query = query;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public OperationPreview preview(String payload) {
        GearItem gear = gearByPayload(payload);
        BorrowRequest request = requests.findByGearAndStatusIn(gear.getId(), OUT)
                .orElseThrow(() -> BusinessException.badRequest("该器材没有待归还的借用"));
        CheckoutRecord checkout = checkouts.findByRequestId(request.getId())
                .orElseThrow(() -> BusinessException.badRequest("没有找到领用记录"));
        return new OperationPreview(
                request.getId(),
                request.getRequestNo(),
                request.getBorrower().getDisplayName(),
                request.getPurpose(),
                request.getStatus().name(),
                checkout.getDueAt(),
                views.gear(gear));
    }

    @Transactional
    public BorrowDetail returnGear(ReturnRequest body) {
        GearItem gear = gearItems.lockById(gearByPayload(body.payload()).getId())
                .orElseThrow(() -> BusinessException.notFound("没有找到该二维码对应的器材"));
        BorrowRequest request = resolveRequest(body.requestId(), gear);
        if (gear.getStatus() != GearStatus.CHECKED_OUT) {
            throw BusinessException.badRequest("器材不是借出状态，不能归还");
        }
        CheckoutRecord checkout = checkouts.findByRequestId(request.getId())
                .orElseThrow(() -> BusinessException.badRequest("没有找到领用记录"));
        List<AccessoryCheck> checks = AccessoryCheckFactory.build(
                CheckPhase.RETURN, gear.getAccessories(), body.accessories());
        boolean complete = AccessoryCheckFactory.complete(checks);
        boolean markedDamaged = body.itemCondition() == ItemCondition.DAMAGED;
        if (!complete && !markedDamaged) {
            throw BusinessException.badRequest("配件数量与档案不一致，请将器材状况选为损坏并填写说明");
        }
        if (markedDamaged && (Texts.blankToNull(body.damageDescription()) == null || body.damageSeverity() == null)) {
            throw BusinessException.badRequest("请填写损坏说明和损坏程度");
        }
        UserAccount operator = users.findById(CurrentUser.require().getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        ReturnRecord record = new ReturnRecord();
        record.setRequest(request);
        record.setCheckout(checkout);
        record.setGearItem(gear);
        record.setOperator(operator);
        record.setQrPayload(QrPayloads.of(gear.getQrToken()));
        record.setReturnedAt(LocalDateTime.now());
        record.setItemCondition(body.itemCondition());
        record.setNote(Texts.blankToNull(body.note()));
        record.setAccessoryComplete(complete);
        returns.saveAndFlush(record);
        for (AccessoryCheck check : checks) {
            check.setReturnRecord(record);
        }
        accessoryChecks.saveAll(checks);
        if (markedDamaged) {
            DamageRecord damage = new DamageRecord();
            damage.setRequest(request);
            damage.setGearItem(gear);
            damage.setReturnRecord(record);
            damage.setReporter(operator);
            damage.setDescription(body.damageDescription().trim());
            damage.setSeverity(body.damageSeverity());
            damage.setCreatedAt(LocalDateTime.now());
            damages.save(damage);
        }
        boolean hasDamage = markedDamaged || damages.countByRequestId(request.getId()) > 0;
        gear.setStatus(hasDamage ? GearStatus.DAMAGED : GearStatus.AVAILABLE);
        request.setStatus(RequestStatus.RETURNED);
        reminders.findByRequestId(request.getId()).ifPresent(reminder -> {
            if (reminder.getStatus() == ReminderStatus.OPEN) {
                reminder.setStatus(ReminderStatus.ACKNOWLEDGED);
            }
        });
        return query.detailOf(request.getId());
    }

    private BorrowRequest resolveRequest(Long requestId, GearItem gear) {
        BorrowRequest request;
        if (requestId != null) {
            request = requests.findDetailedById(requestId)
                    .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
            if (!request.getGearItem().getId().equals(gear.getId())) {
                throw BusinessException.badRequest("二维码与借用的器材不一致");
            }
        } else {
            request = requests.findByGearAndStatusIn(gear.getId(), OUT)
                    .orElseThrow(() -> BusinessException.badRequest("该器材没有待归还的借用"));
        }
        if (!OUT.contains(request.getStatus())) {
            throw BusinessException.badRequest("该借用不是待归还状态");
        }
        return request;
    }

    private GearItem gearByPayload(String payload) {
        String token = QrPayloads.tokenOf(payload);
        return gearItems.findByQrToken(token)
                .orElseThrow(() -> BusinessException.notFound("没有找到该二维码对应的器材"));
    }
}
