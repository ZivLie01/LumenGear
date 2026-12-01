package com.lumengear.service;

import com.lumengear.domain.AccessoryCheck;
import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckPhase;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.CheckoutRequest;
import com.lumengear.dto.ApiModels.OperationPreview;
import com.lumengear.repo.AccessoryCheckRepository;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.CheckoutRecordRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.support.BusinessException;
import com.lumengear.support.QrPayloads;
import com.lumengear.support.Texts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutService {

    private final GearItemRepository gearItems;
    private final BorrowRequestRepository requests;
    private final CheckoutRecordRepository checkouts;
    private final AccessoryCheckRepository accessoryChecks;
    private final UserAccountRepository users;
    private final BorrowQueryService query;
    private final ViewMapper views;

    public CheckoutService(
            GearItemRepository gearItems,
            BorrowRequestRepository requests,
            CheckoutRecordRepository checkouts,
            AccessoryCheckRepository accessoryChecks,
            UserAccountRepository users,
            BorrowQueryService query,
            ViewMapper views) {
        this.gearItems = gearItems;
        this.requests = requests;
        this.checkouts = checkouts;
        this.accessoryChecks = accessoryChecks;
        this.users = users;
        this.query = query;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public OperationPreview preview(String payload) {
        GearItem gear = gearByPayload(payload);
        BorrowRequest request = requests.findByGearAndStatus(gear.getId(), RequestStatus.APPROVED)
                .orElseThrow(() -> BusinessException.badRequest("该器材没有待领用的已通过申请"));
        return new OperationPreview(
                request.getId(),
                request.getRequestNo(),
                request.getBorrower().getDisplayName(),
                request.getPurpose(),
                request.getStatus().name(),
                request.getExpectedReturnAt(),
                views.gear(gear));
    }

    @Transactional
    public BorrowDetail checkout(CheckoutRequest body) {
        GearItem gear = gearItems.lockById(gearByPayload(body.payload()).getId())
                .orElseThrow(() -> BusinessException.notFound("没有找到该二维码对应的器材"));
        BorrowRequest request = resolveRequest(body.requestId(), gear);
        if (gear.getStatus() != GearStatus.RESERVED) {
            throw BusinessException.badRequest("器材不是已预约状态，不能领用");
        }
        List<AccessoryCheck> checks = AccessoryCheckFactory.build(
                CheckPhase.CHECKOUT, gear.getAccessories(), body.accessories());
        boolean complete = AccessoryCheckFactory.complete(checks);
        UserAccount operator = users.findById(CurrentUser.require().getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        CheckoutRecord record = new CheckoutRecord();
        record.setRequest(request);
        record.setGearItem(gear);
        record.setOperator(operator);
        record.setQrPayload(QrPayloads.of(gear.getQrToken()));
        record.setCheckedOutAt(LocalDateTime.now());
        record.setDueAt(request.getExpectedReturnAt());
        record.setNote(Texts.blankToNull(body.note()));
        record.setAccessoryComplete(complete);
        checkouts.saveAndFlush(record);
        for (AccessoryCheck check : checks) {
            check.setCheckout(record);
        }
        accessoryChecks.saveAll(checks);
        request.setStatus(RequestStatus.CHECKED_OUT);
        gear.setStatus(GearStatus.CHECKED_OUT);
        return query.detailOf(request.getId());
    }

    private BorrowRequest resolveRequest(Long requestId, GearItem gear) {
        BorrowRequest request;
        if (requestId != null) {
            request = requests.findDetailedById(requestId)
                    .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
            if (!request.getGearItem().getId().equals(gear.getId())) {
                throw BusinessException.badRequest("二维码与申请的器材不一致");
            }
        } else {
            request = requests.findByGearAndStatus(gear.getId(), RequestStatus.APPROVED)
                    .orElseThrow(() -> BusinessException.badRequest("该器材没有待领用的已通过申请"));
        }
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw BusinessException.badRequest("该申请不是待领用状态");
        }
        return request;
    }

    private GearItem gearByPayload(String payload) {
        String token = QrPayloads.tokenOf(payload);
        return gearItems.findByQrToken(token)
                .orElseThrow(() -> BusinessException.notFound("没有找到该二维码对应的器材"));
    }
}
