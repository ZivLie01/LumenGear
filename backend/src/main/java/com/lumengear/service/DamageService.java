package com.lumengear.service;

import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.DamageRecord;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.CreateDamageRequest;
import com.lumengear.dto.ApiModels.DamageView;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.DamageRecordRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.support.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class DamageService {

    private static final Set<RequestStatus> RECORDABLE = EnumSet.of(
            RequestStatus.CHECKED_OUT, RequestStatus.OVERDUE, RequestStatus.RETURNED);

    private final DamageRecordRepository damages;
    private final BorrowRequestRepository requests;
    private final GearItemRepository gearItems;
    private final UserAccountRepository users;
    private final ViewMapper views;

    public DamageService(
            DamageRecordRepository damages,
            BorrowRequestRepository requests,
            GearItemRepository gearItems,
            UserAccountRepository users,
            ViewMapper views) {
        this.damages = damages;
        this.requests = requests;
        this.gearItems = gearItems;
        this.users = users;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public List<DamageView> list() {
        return damages.findAllByOrderByCreatedAtDesc().stream().map(views::damage).toList();
    }

    @Transactional
    public DamageView create(CreateDamageRequest body) {
        BorrowRequest request = requests.findDetailedById(body.requestId())
                .orElseThrow(() -> BusinessException.notFound("借用申请不存在"));
        if (!RECORDABLE.contains(request.getStatus())) {
            throw BusinessException.badRequest("只有借出中、逾期或已归还的记录可以登记损坏");
        }
        GearItem gear = gearItems.lockById(request.getGearItem().getId())
                .orElseThrow(() -> BusinessException.notFound("器材不存在"));
        UserAccount reporter = users.findById(CurrentUser.require().getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        DamageRecord record = new DamageRecord();
        record.setRequest(request);
        record.setGearItem(gear);
        record.setReporter(reporter);
        record.setDescription(body.description().trim());
        record.setSeverity(body.severity());
        record.setCreatedAt(LocalDateTime.now());
        damages.save(record);
        if (request.getStatus() == RequestStatus.RETURNED && gear.getStatus() != GearStatus.RETIRED) {
            gear.setStatus(GearStatus.DAMAGED);
        }
        return views.damage(record);
    }
}
