package com.lumengear.service;

import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.Role;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.CreateBorrowRequest;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.security.UserPrincipal;
import com.lumengear.support.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Set;

@Service
public class BorrowService {

    private static final Set<RequestStatus> OPEN = EnumSet.of(
            RequestStatus.PENDING,
            RequestStatus.APPROVED,
            RequestStatus.CHECKED_OUT,
            RequestStatus.OVERDUE);

    private final BorrowRequestRepository requests;
    private final GearItemRepository gearItems;
    private final UserAccountRepository users;
    private final BorrowQueryService query;

    public BorrowService(
            BorrowRequestRepository requests,
            GearItemRepository gearItems,
            UserAccountRepository users,
            BorrowQueryService query) {
        this.requests = requests;
        this.gearItems = gearItems;
        this.users = users;
        this.query = query;
    }

    @Transactional
    public BorrowDetail create(CreateBorrowRequest body) {
        UserPrincipal current = CurrentUser.require();
        if (current.getRole() != Role.BORROWER) {
            throw BusinessException.forbidden("只有借用人可以提交申请");
        }
        if (!body.expectedReturnAt().isAfter(body.expectedCheckoutAt())) {
            throw BusinessException.badRequest("预计归还时间要晚于预计领用时间");
        }
        if (!body.expectedReturnAt().isAfter(LocalDateTime.now())) {
            throw BusinessException.badRequest("预计归还时间要晚于当前时间");
        }
        GearItem gear = gearItems.lockById(body.gearItemId())
                .orElseThrow(() -> BusinessException.notFound("器材不存在"));
        if (gear.getStatus() == GearStatus.RETIRED) {
            throw BusinessException.badRequest("该器材已停用");
        }
        if (gear.getStatus() == GearStatus.DAMAGED) {
            throw BusinessException.badRequest("器材损坏待修，暂不可借");
        }
        if (gear.getStatus() != GearStatus.AVAILABLE) {
            throw BusinessException.badRequest("该器材当前不在库，无法申请");
        }
        if (requests.existsByBorrowerIdAndGearItemIdAndStatusIn(current.getId(), gear.getId(), OPEN)) {
            throw BusinessException.badRequest("你已有该器材的未完成申请");
        }
        UserAccount borrower = users.findById(current.getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        BorrowRequest request = new BorrowRequest();
        request.setRequestNo(nextRequestNo());
        request.setBorrower(borrower);
        request.setGearItem(gear);
        request.setPurpose(body.purpose().trim());
        request.setExpectedCheckoutAt(body.expectedCheckoutAt());
        request.setExpectedReturnAt(body.expectedReturnAt());
        request.setStatus(RequestStatus.PENDING);
        requests.save(request);
        return query.detailOf(request.getId());
    }

    @Transactional
    public BorrowDetail cancel(Long id) {
        BorrowRequest request = requests.findDetailedById(id)
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        UserPrincipal current = CurrentUser.require();
        if (current.getRole() != Role.BORROWER || !request.getBorrower().getId().equals(current.getId())) {
            throw BusinessException.forbidden("只能取消自己的申请");
        }
        if (request.getStatus() == RequestStatus.APPROVED) {
            GearItem gear = gearItems.lockById(request.getGearItem().getId())
                    .orElseThrow(() -> BusinessException.notFound("器材不存在"));
            if (gear.getStatus() == GearStatus.RESERVED) {
                gear.setStatus(GearStatus.AVAILABLE);
            }
        } else if (request.getStatus() != RequestStatus.PENDING) {
            throw BusinessException.badRequest("当前状态不能取消");
        }
        request.setStatus(RequestStatus.CANCELLED);
        return query.detailOf(request.getId());
    }

    @Transactional
    public BorrowDetail approve(Long id) {
        BorrowRequest request = requests.findDetailedById(id)
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw BusinessException.badRequest("只有待审核的申请可以通过");
        }
        GearItem gear = gearItems.lockById(request.getGearItem().getId())
                .orElseThrow(() -> BusinessException.notFound("器材不存在"));
        if (gear.getStatus() != GearStatus.AVAILABLE) {
            throw BusinessException.badRequest("器材当前不是在库状态，不能通过该申请");
        }
        UserAccount reviewer = users.findById(CurrentUser.require().getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        request.setStatus(RequestStatus.APPROVED);
        request.setReviewer(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        request.setRejectReason(null);
        gear.setStatus(GearStatus.RESERVED);
        return query.detailOf(request.getId());
    }

    @Transactional
    public BorrowDetail reject(Long id, String reason) {
        BorrowRequest request = requests.findDetailedById(id)
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw BusinessException.badRequest("只有待审核的申请可以驳回");
        }
        UserAccount reviewer = users.findById(CurrentUser.require().getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectReason(reason.trim());
        request.setReviewer(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        return query.detailOf(request.getId());
    }

    private String nextRequestNo() {
        String prefix = "BR" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        long sequence = requests.countByRequestNoStartingWith(prefix) + 1;
        return prefix + String.format("%04d", sequence);
    }
}
