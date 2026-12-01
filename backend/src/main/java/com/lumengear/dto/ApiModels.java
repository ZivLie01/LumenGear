package com.lumengear.dto;

import com.lumengear.domain.AccessoryType;
import com.lumengear.domain.DamageSeverity;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.ItemCondition;
import com.lumengear.domain.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ApiModels {

    private ApiModels() {
    }

    public record UserView(
            Long id,
            String username,
            String displayName,
            String role,
            String phone,
            boolean enabled
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "请填写用户名") @Size(max = 64, message = "用户名过长") String username,
            @NotBlank(message = "请填写密码") @Size(max = 64, message = "密码过长") String password
    ) {
    }

    public record LoginResponse(String token, UserView user) {
    }

    public record CreateUserRequest(
            @NotBlank(message = "请填写用户名") @Size(max = 64, message = "用户名过长") String username,
            @NotBlank(message = "请填写密码") @Size(min = 6, max = 64, message = "密码长度需要 6 到 64 位") String password,
            @NotBlank(message = "请填写姓名") @Size(max = 64, message = "姓名过长") String displayName,
            @NotNull(message = "请选择角色") Role role,
            @Size(max = 32, message = "电话过长") String phone
    ) {
    }

    public record UpdateUserRequest(
            @NotBlank(message = "请填写姓名") @Size(max = 64, message = "姓名过长") String displayName,
            @Size(max = 32, message = "电话过长") String phone,
            @NotNull(message = "请选择角色") Role role,
            @NotNull(message = "请选择账号状态") Boolean enabled,
            @Size(min = 6, max = 64, message = "密码长度需要 6 到 64 位") String password
    ) {
    }

    public record AccessoryInput(
            @NotNull(message = "请选择配件类型") AccessoryType accessoryType,
            @NotBlank(message = "请填写配件名称") @Size(max = 128, message = "配件名称过长") String name,
            @NotNull(message = "请填写配件数量") @Min(value = 1, message = "配件数量至少为 1") @Max(value = 99, message = "配件数量过大") Integer expectedQuantity
    ) {
    }

    public record GearRequest(
            @NotBlank(message = "请填写器材编号") @Size(max = 64, message = "器材编号过长") String assetCode,
            @NotBlank(message = "请填写器材名称") @Size(max = 128, message = "器材名称过长") String name,
            @NotBlank(message = "请填写分类") @Size(max = 64, message = "分类过长") String category,
            @Size(max = 64, message = "品牌过长") String brand,
            @Size(max = 64, message = "型号过长") String model,
            @Size(max = 64, message = "序列号过长") String serialNo,
            @Size(max = 128, message = "存放位置过长") String location,
            @Size(max = 500, message = "说明过长") String description,
            @NotNull(message = "请提交配件列表") @Valid List<AccessoryInput> accessories
    ) {
    }

    public record GearUpdateRequest(
            @NotBlank(message = "请填写器材名称") @Size(max = 128, message = "器材名称过长") String name,
            @NotBlank(message = "请填写分类") @Size(max = 64, message = "分类过长") String category,
            @Size(max = 64, message = "品牌过长") String brand,
            @Size(max = 64, message = "型号过长") String model,
            @Size(max = 64, message = "序列号过长") String serialNo,
            @Size(max = 128, message = "存放位置过长") String location,
            @Size(max = 500, message = "说明过长") String description,
            @NotNull(message = "请提交配件列表") @Valid List<AccessoryInput> accessories
    ) {
    }

    public record GearStatusRequest(@NotNull(message = "请选择状态") GearStatus status) {
    }

    public record AccessoryView(Long id, String accessoryType, String name, int expectedQuantity) {
    }

    public record GearView(
            Long id,
            String assetCode,
            String name,
            String category,
            String brand,
            String model,
            String serialNo,
            String status,
            String location,
            String description,
            String qrToken,
            String qrPayload,
            List<AccessoryView> accessories
    ) {
    }

    public record CreateBorrowRequest(
            @NotNull(message = "请选择器材") Long gearItemId,
            @NotBlank(message = "请填写借用用途") @Size(max = 500, message = "用途过长") String purpose,
            @NotNull(message = "请选择预计领用时间") LocalDateTime expectedCheckoutAt,
            @NotNull(message = "请选择预计归还时间") LocalDateTime expectedReturnAt
    ) {
    }

    public record RejectRequest(
            @NotBlank(message = "请填写驳回原因") @Size(max = 500, message = "驳回原因过长") String reason
    ) {
    }

    public record AccessoryActual(
            @NotNull(message = "缺少配件") Long accessoryId,
            @NotNull(message = "请填写实点数量") @Min(value = 0, message = "实点数量不能为负") @Max(value = 99, message = "实点数量过大") Integer actualQuantity
    ) {
    }

    public record CheckoutRequest(
            @NotBlank(message = "请输入二维码内容") @Size(max = 128, message = "二维码内容过长") String payload,
            Long requestId,
            @NotNull(message = "请核对配件") @Valid List<AccessoryActual> accessories,
            @Size(max = 500, message = "备注过长") String note
    ) {
    }

    public record ReturnRequest(
            @NotBlank(message = "请输入二维码内容") @Size(max = 128, message = "二维码内容过长") String payload,
            Long requestId,
            @NotNull(message = "请核对配件") @Valid List<AccessoryActual> accessories,
            @NotNull(message = "请选择器材状况") ItemCondition itemCondition,
            @Size(max = 500, message = "备注过长") String note,
            @Size(max = 1000, message = "损坏说明过长") String damageDescription,
            DamageSeverity damageSeverity
    ) {
    }

    public record PayloadRequest(
            @NotBlank(message = "请输入二维码内容") @Size(max = 128, message = "二维码内容过长") String payload
    ) {
    }

    public record AccessoryCheckView(
            Long accessoryId,
            String accessoryType,
            String accessoryName,
            int expectedQuantity,
            int actualQuantity,
            boolean matched
    ) {
    }

    public record CheckoutView(
            Long id,
            String operatorName,
            String qrPayload,
            LocalDateTime checkedOutAt,
            LocalDateTime dueAt,
            String note,
            boolean accessoryComplete,
            List<AccessoryCheckView> accessories
    ) {
    }

    public record ReturnView(
            Long id,
            String operatorName,
            String qrPayload,
            LocalDateTime returnedAt,
            String itemCondition,
            String note,
            boolean accessoryComplete,
            List<AccessoryCheckView> accessories
    ) {
    }

    public record ReminderView(
            Long id,
            Long requestId,
            String requestNo,
            Long borrowerId,
            String borrowerName,
            Long gearItemId,
            String gearName,
            String assetCode,
            LocalDateTime dueAt,
            LocalDateTime remindedAt,
            String message,
            String status
    ) {
    }

    public record DamageView(
            Long id,
            Long requestId,
            String requestNo,
            Long gearItemId,
            String gearName,
            String assetCode,
            String reporterName,
            String description,
            String severity,
            LocalDateTime createdAt
    ) {
    }

    public record BorrowSummary(
            Long id,
            String requestNo,
            Long gearItemId,
            String gearName,
            String assetCode,
            String qrPayload,
            Long borrowerId,
            String borrowerName,
            String purpose,
            LocalDateTime expectedCheckoutAt,
            LocalDateTime expectedReturnAt,
            String status,
            String rejectReason,
            LocalDateTime createdAt
    ) {
    }

    public record BorrowDetail(
            Long id,
            String requestNo,
            Long gearItemId,
            String gearName,
            String assetCode,
            String qrPayload,
            Long borrowerId,
            String borrowerName,
            String borrowerPhone,
            String purpose,
            LocalDateTime expectedCheckoutAt,
            LocalDateTime expectedReturnAt,
            String status,
            String rejectReason,
            String reviewerName,
            LocalDateTime reviewedAt,
            LocalDateTime createdAt,
            CheckoutView checkout,
            ReturnView returnRecord,
            List<ReminderView> reminders,
            List<DamageView> damages
    ) {
    }

    public record OperationPreview(
            Long requestId,
            String requestNo,
            String borrowerName,
            String purpose,
            String requestStatus,
            LocalDateTime dueAt,
            GearView gear
    ) {
    }

    public record CreateDamageRequest(
            @NotNull(message = "请选择借用记录") Long requestId,
            @NotBlank(message = "请填写损坏说明") @Size(max = 1000, message = "损坏说明过长") String description,
            @NotNull(message = "请选择损坏程度") DamageSeverity severity
    ) {
    }

    public record ScanResult(int created) {
    }

    public record StatsView(
            long gearTotal,
            Map<String, Long> gearByStatus,
            Map<String, Long> requestByStatus,
            long activeLoans,
            long overdueLoans,
            long pendingApprovals,
            long openReminders,
            long damageTotal
    ) {
    }
}
