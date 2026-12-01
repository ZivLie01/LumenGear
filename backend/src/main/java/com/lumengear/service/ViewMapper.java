package com.lumengear.service;

import com.lumengear.domain.AccessoryCheck;
import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.DamageRecord;
import com.lumengear.domain.GearAccessory;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.OverdueReminder;
import com.lumengear.domain.ReturnRecord;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.AccessoryCheckView;
import com.lumengear.dto.ApiModels.AccessoryView;
import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.BorrowSummary;
import com.lumengear.dto.ApiModels.CheckoutView;
import com.lumengear.dto.ApiModels.DamageView;
import com.lumengear.dto.ApiModels.GearView;
import com.lumengear.dto.ApiModels.ReminderView;
import com.lumengear.dto.ApiModels.ReturnView;
import com.lumengear.dto.ApiModels.UserView;
import com.lumengear.support.QrPayloads;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ViewMapper {

    public UserView user(UserAccount user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole().name(),
                user.getPhone(),
                user.isEnabled());
    }

    public GearView gear(GearItem gear) {
        List<AccessoryView> accessories = gear.getAccessories().stream().map(this::accessory).toList();
        return new GearView(
                gear.getId(),
                gear.getAssetCode(),
                gear.getName(),
                gear.getCategory(),
                gear.getBrand(),
                gear.getModel(),
                gear.getSerialNo(),
                gear.getStatus().name(),
                gear.getLocation(),
                gear.getDescription(),
                gear.getQrToken(),
                QrPayloads.of(gear.getQrToken()),
                accessories);
    }

    public AccessoryView accessory(GearAccessory accessory) {
        return new AccessoryView(
                accessory.getId(),
                accessory.getAccessoryType().name(),
                accessory.getName(),
                accessory.getExpectedQuantity());
    }

    public BorrowSummary summary(BorrowRequest request) {
        GearItem gear = request.getGearItem();
        return new BorrowSummary(
                request.getId(),
                request.getRequestNo(),
                gear.getId(),
                gear.getName(),
                gear.getAssetCode(),
                QrPayloads.of(gear.getQrToken()),
                request.getBorrower().getId(),
                request.getBorrower().getDisplayName(),
                request.getPurpose(),
                request.getExpectedCheckoutAt(),
                request.getExpectedReturnAt(),
                request.getStatus().name(),
                request.getRejectReason(),
                request.getCreatedAt());
    }

    public BorrowDetail detail(
            BorrowRequest request,
            CheckoutView checkout,
            ReturnView returnRecord,
            List<ReminderView> reminders,
            List<DamageView> damages) {
        GearItem gear = request.getGearItem();
        return new BorrowDetail(
                request.getId(),
                request.getRequestNo(),
                gear.getId(),
                gear.getName(),
                gear.getAssetCode(),
                QrPayloads.of(gear.getQrToken()),
                request.getBorrower().getId(),
                request.getBorrower().getDisplayName(),
                request.getBorrower().getPhone(),
                request.getPurpose(),
                request.getExpectedCheckoutAt(),
                request.getExpectedReturnAt(),
                request.getStatus().name(),
                request.getRejectReason(),
                request.getReviewer() == null ? null : request.getReviewer().getDisplayName(),
                request.getReviewedAt(),
                request.getCreatedAt(),
                checkout,
                returnRecord,
                reminders,
                damages);
    }

    public CheckoutView checkout(CheckoutRecord record, List<AccessoryCheck> checks) {
        return new CheckoutView(
                record.getId(),
                record.getOperator().getDisplayName(),
                record.getQrPayload(),
                record.getCheckedOutAt(),
                record.getDueAt(),
                record.getNote(),
                record.isAccessoryComplete(),
                checks.stream().map(this::check).toList());
    }

    public ReturnView returnRecord(ReturnRecord record, List<AccessoryCheck> checks) {
        return new ReturnView(
                record.getId(),
                record.getOperator().getDisplayName(),
                record.getQrPayload(),
                record.getReturnedAt(),
                record.getItemCondition().name(),
                record.getNote(),
                record.isAccessoryComplete(),
                checks.stream().map(this::check).toList());
    }

    public AccessoryCheckView check(AccessoryCheck check) {
        return new AccessoryCheckView(
                check.getAccessoryId(),
                check.getAccessoryType().name(),
                check.getAccessoryName(),
                check.getExpectedQuantity(),
                check.getActualQuantity(),
                check.isMatched());
    }

    public ReminderView reminder(OverdueReminder reminder) {
        return new ReminderView(
                reminder.getId(),
                reminder.getRequest().getId(),
                reminder.getRequest().getRequestNo(),
                reminder.getBorrower().getId(),
                reminder.getBorrower().getDisplayName(),
                reminder.getGearItem().getId(),
                reminder.getGearItem().getName(),
                reminder.getGearItem().getAssetCode(),
                reminder.getDueAt(),
                reminder.getRemindedAt(),
                reminder.getMessage(),
                reminder.getStatus().name());
    }

    public DamageView damage(DamageRecord record) {
        return new DamageView(
                record.getId(),
                record.getRequest().getId(),
                record.getRequest().getRequestNo(),
                record.getGearItem().getId(),
                record.getGearItem().getName(),
                record.getGearItem().getAssetCode(),
                record.getReporter().getDisplayName(),
                record.getDescription(),
                record.getSeverity().name(),
                record.getCreatedAt());
    }
}
