package com.lumengear.seed;

import com.lumengear.domain.AccessoryCheck;
import com.lumengear.domain.AccessoryType;
import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.CheckPhase;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.domain.DamageRecord;
import com.lumengear.domain.DamageSeverity;
import com.lumengear.domain.GearAccessory;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.ItemCondition;
import com.lumengear.domain.OverdueReminder;
import com.lumengear.domain.ReminderStatus;
import com.lumengear.domain.RequestStatus;
import com.lumengear.domain.ReturnRecord;
import com.lumengear.domain.Role;
import com.lumengear.domain.UserAccount;
import com.lumengear.repo.AccessoryCheckRepository;
import com.lumengear.repo.BorrowRequestRepository;
import com.lumengear.repo.CheckoutRecordRepository;
import com.lumengear.repo.DamageRecordRepository;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.OverdueReminderRepository;
import com.lumengear.repo.ReturnRecordRepository;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.support.QrPayloads;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final DateTimeFormatter NO_DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter REMINDER_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserAccountRepository users;
    private final GearItemRepository gearItems;
    private final BorrowRequestRepository requests;
    private final CheckoutRecordRepository checkouts;
    private final ReturnRecordRepository returns;
    private final AccessoryCheckRepository accessoryChecks;
    private final OverdueReminderRepository reminders;
    private final DamageRecordRepository damages;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemo;
    private final String initialAdminPassword;

    public DataSeeder(
            UserAccountRepository users,
            GearItemRepository gearItems,
            BorrowRequestRepository requests,
            CheckoutRecordRepository checkouts,
            ReturnRecordRepository returns,
            AccessoryCheckRepository accessoryChecks,
            OverdueReminderRepository reminders,
            DamageRecordRepository damages,
            PasswordEncoder passwordEncoder,
            @Value("${lumengear.seed.demo:true}") boolean seedDemo,
            @Value("${lumengear.seed.initial-admin-password:}") String initialAdminPassword) {
        this.users = users;
        this.gearItems = gearItems;
        this.requests = requests;
        this.checkouts = checkouts;
        this.returns = returns;
        this.accessoryChecks = accessoryChecks;
        this.reminders = reminders;
        this.damages = damages;
        this.passwordEncoder = passwordEncoder;
        this.seedDemo = seedDemo;
        this.initialAdminPassword = initialAdminPassword == null ? "" : initialAdminPassword.trim();
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedDemo) {
            seedProductionAdmin();
            return;
        }

        UserAccount admin = ensureUser("admin", "admin123", "陈予", Role.ADMIN, "13800000001");
        UserAccount staff = ensureUser("staff", "staff123", "周衡", Role.STAFF, "13800000002");
        UserAccount borrower = ensureUser("borrower", "borrower123", "林晓", Role.BORROWER, "13800000003");
        UserAccount muye = ensureUser("muye", "borrower123", "张牧野", Role.BORROWER, "13800000004");
        UserAccount sujin = ensureUser("sujin", "borrower123", "苏瑾", Role.BORROWER, "13800000005");
        UserAccount shenqing = ensureUser("shenqing", "borrower123", "沈青", Role.BORROWER, "13800000006");

        ensureGear("LG-CAM-001", "索尼 A7M4 套机", "机身套装", "索尼", "ILCE-7M4", "SN-A7M4-001",
                "器材柜 A-01", "社团外拍常用机身，含常用变焦镜头。", "lg-seed-a7m4",
                accessory(AccessoryType.LENS, "索尼 FE 24-70mm F2.8 GM II", 1),
                accessory(AccessoryType.BATTERY, "索尼 NP-FZ100", 2),
                accessory(AccessoryType.MEMORY_CARD, "128GB SD 存储卡", 2));
        GearItem r6 = ensureGear("LG-CAM-002", "佳能 EOS R6", "机身套装", "佳能", "EOS R6", "SN-R6-002",
                "器材柜 A-02", "活动跟拍机身，配标准变焦镜头。", "lg-seed-r6",
                accessory(AccessoryType.LENS, "佳能 RF 24-105mm F4", 1),
                accessory(AccessoryType.BATTERY, "佳能 LP-E6NH", 2),
                accessory(AccessoryType.MEMORY_CARD, "64GB SD 存储卡", 1));
        GearItem xt5 = ensureGear("LG-CAM-003", "富士 X-T5", "机身套装", "富士", "X-T5", "SN-XT5-003",
                "器材柜 B-01", "人像与静物拍摄机身。", "lg-seed-xt5",
                accessory(AccessoryType.LENS, "富士 XF 33mm F1.4 R LM WR", 1),
                accessory(AccessoryType.BATTERY, "富士 NP-W235", 1),
                accessory(AccessoryType.MEMORY_CARD, "128GB SD 存储卡", 1));
        GearItem fx3 = ensureGear("LG-CAM-004", "索尼 FX3 全画幅电影机", "电影机身", "索尼", "ILME-FX3", "SN-FX3-004",
                "器材柜 A-03", "毕业短片与双机位主摄电影机身，配 XLR 音频手柄。", "lg-seed-fx3",
                accessory(AccessoryType.OTHER, "XLR 音频手柄单元", 1),
                accessory(AccessoryType.BATTERY, "索尼 NP-FZ100 电池", 3),
                accessory(AccessoryType.MEMORY_CARD, "160GB CFexpress Type A 存储卡", 2));
        GearItem gm70200 = ensureGear("LG-LEN-001", "索尼 FE 70-200mm F2.8 GM II", "长焦变焦镜头", "索尼", "SEL70200GM2", "SN-70200-001",
                "防潮箱 L-01", "活动舞台与远景特写常用长焦恒定大光圈镜头。", "lg-seed-70200gm2",
                accessory(AccessoryType.OTHER, "原厂遮光罩 ALC-SH167", 1),
                accessory(AccessoryType.OTHER, "77mm UV 保护滤镜", 1),
                accessory(AccessoryType.OTHER, "脚架环快装底座", 1));
        GearItem sigma35 = ensureGear("LG-LEN-002", "适马 35mm F1.4 DG DN Art", "大光圈定焦镜头", "适马", "35mm F1.4 Art", "SN-SG35-002",
                "防潮箱 L-02", "弱光人文与环境人像定焦镜头。", "lg-seed-sigma35",
                accessory(AccessoryType.OTHER, "花瓣遮光罩 LH728-01", 1),
                accessory(AccessoryType.OTHER, "前后镜头盖套装", 1));
        ensureGear("LG-LGT-001", "爱图仕 LS 600d Pro 常亮影视灯", "影视补光灯", "爱图仕", "LS 600d Pro", "SN-600D-001",
                "灯光架 C-01", "棚内主光与外景压日光高功率常亮灯。", "lg-seed-600d",
                accessory(AccessoryType.OTHER, "控制盒与电源线套装", 1),
                accessory(AccessoryType.OTHER, "标准保荣口反光罩", 1),
                accessory(AccessoryType.BATTERY, "V 口 190Wh 锂电池", 2));
        GearItem pavotube = ensureGear("LG-LGT-002", "南光 Pavotube II 30X 像素棒灯套装", "创意棒灯", "南光", "Pavotube II 30X", "SN-PT30X-002",
                "灯光架 C-02", "支持全彩与动态灯效的双支创意氛围棒灯。", "lg-seed-30x",
                accessory(AccessoryType.OTHER, "双灯便携软包", 1),
                accessory(AccessoryType.OTHER, "电源适配器", 2),
                accessory(AccessoryType.OTHER, "控光蛋格网格", 2));
        GearItem rs4 = ensureGear("LG-GIM-001", "大疆 RS 4 Pro 手持稳定器", "三轴稳定器", "大疆", "DJI RS 4 Pro", "SN-RS4P-001",
                "器材柜 D-01", "电影机与微单移动跟拍三轴手持稳定器。", "lg-seed-rs4pro",
                accessory(AccessoryType.BATTERY, "BG30 续航手柄电池", 1),
                accessory(AccessoryType.OTHER, "双层快装板套装", 1),
                accessory(AccessoryType.OTHER, "跟焦电机与齿条", 1));
        GearItem mavic3 = ensureGear("LG-GIM-002", "大疆 Mavic 3 Pro 航拍套装", "航拍飞行器", "大疆", "Mavic 3 Pro", "SN-MV3P-002",
                "防潮箱 E-01", "校园室外空旷场地航拍专用，严禁教学楼内起飞。", "lg-seed-mavic3",
                accessory(AccessoryType.OTHER, "DJI RC Pro 带屏遥控器", 1),
                accessory(AccessoryType.BATTERY, "智能飞行电池", 3),
                accessory(AccessoryType.MEMORY_CARD, "256GB microSD 存储卡", 1),
                accessory(AccessoryType.OTHER, "ND 减光滤镜套装", 1));
        GearItem mic2 = ensureGear("LG-MIC-001", "大疆 DJI Mic 2 一拖二无线麦克风", "无线收音", "大疆", "DJI Mic 2", "SN-MIC2-001",
                "收音抽屉 F-01", "双人采访与短片同期无线收音系统。", "lg-seed-djimic2",
                accessory(AccessoryType.OTHER, "充电收纳盒（两发一收）", 1),
                accessory(AccessoryType.OTHER, "防风毛衣", 2),
                accessory(AccessoryType.OTHER, "3.5mm 相机连接线", 1));
        GearItem tripod = ensureGear("LG-TRI-001", "米泊 MTT609A 碳纤维三脚架", "影视三脚架", "米泊", "MTT609A", "SN-TRI-001",
                "脚架区 G-01", "承重 15kg 液压阻尼云台碳纤维摄像三脚架。", "lg-seed-mtt609",
                accessory(AccessoryType.OTHER, "液压阻尼云台手柄", 1),
                accessory(AccessoryType.OTHER, "标准快装板", 1),
                accessory(AccessoryType.OTHER, "加厚脚架背袋", 1));

        if (requests.count() == 0) {
            seedWorkflowRecords(admin, staff, borrower, muye, sujin, shenqing,
                    xt5, tripod, sigma35, mic2, pavotube, r6, fx3, gm70200, rs4, mavic3);
        }
    }

    private void seedWorkflowRecords(
            UserAccount admin,
            UserAccount staff,
            UserAccount borrower,
            UserAccount muye,
            UserAccount sujin,
            UserAccount shenqing,
            GearItem xt5,
            GearItem tripod,
            GearItem sigma35,
            GearItem mic2,
            GearItem pavotube,
            GearItem r6,
            GearItem fx3,
            GearItem gm70200,
            GearItem rs4,
            GearItem mavic3) {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        Map<LocalDate, Integer> seqByDay = new HashMap<>();

        // 1. 正常完好归还（借用人 林晓 -> 富士 X-T5，器材保持在库）
        LocalDateTime t1Created = now.minusDays(6);
        LocalDateTime t1Out = now.minusDays(6).plusHours(2);
        LocalDateTime t1Due = now.minusDays(4);
        LocalDateTime t1Ret = now.minusDays(4).minusHours(2);
        BorrowRequest r1 = saveRequest(requestNo(seqByDay, t1Created), borrower, xt5,
                "社团秋日校园人文扫街与人像样片拍摄",
                t1Out, t1Due, RequestStatus.RETURNED, staff, t1Created.plusMinutes(30), null, t1Created);
        CheckoutRecord c1 = saveCheckout(r1, xt5, staff, t1Out, t1Due, "机身与镜头表面洁净，配件清点齐全。", true);
        saveReturn(r1, c1, xt5, staff, t1Ret, ItemCondition.GOOD, "按时完好归还，电池已补电。", true, -1);

        // 2. 历史轻微磨损记录（借用人 张牧野 -> 三脚架，器材已修复并保持在库）
        LocalDateTime t2Created = now.minusDays(7);
        LocalDateTime t2Out = now.minusDays(7).plusHours(1);
        LocalDateTime t2Due = now.minusDays(5);
        LocalDateTime t2Ret = now.minusDays(5).minusHours(1);
        BorrowRequest r2 = saveRequest(requestNo(seqByDay, t2Created), muye, tripod,
                "毕业短片定机位夜景延时与室内访谈拍摄",
                t2Out, t2Due, RequestStatus.RETURNED, staff, t2Created.plusMinutes(25), null, t2Created);
        CheckoutRecord c2 = saveCheckout(r2, tripod, staff, t2Out, t2Due, "液压云台锁紧正常。", true);
        ReturnRecord ret2 = saveReturn(r2, c2, tripod, staff, t2Ret, ItemCondition.GOOD, "中轴橡胶垫有磨损，已现场换新备件。", true, -1);
        saveDamage(r2, tripod, ret2, staff, DamageSeverity.MINOR,
                "外景收工发现中轴锁紧扳手橡胶垫轻微磨损，器材室已更换备件并恢复上架。", t2Ret.plusMinutes(10));

        // 3. 损坏待修闭环（借用人 沈青 -> 适马 35mm Art，缺镜头盖且镜片划伤 -> 器材置为 DAMAGED）
        LocalDateTime t3Created = now.minusDays(5);
        LocalDateTime t3Out = now.minusDays(5).plusHours(2);
        LocalDateTime t3Due = now.minusDays(3);
        LocalDateTime t3Ret = now.minusDays(3).minusHours(1);
        BorrowRequest r3 = saveRequest(requestNo(seqByDay, t3Created), shenqing, sigma35,
                "暗光纪实摄影课程外拍作业",
                t3Out, t3Due, RequestStatus.RETURNED, staff, t3Created.plusMinutes(40), null, t3Created);
        CheckoutRecord c3 = saveCheckout(r3, sigma35, staff, t3Out, t3Due, "出库时前后镜片无划痕，遮光罩完好。", true);
        int missingIdx = Math.max(0, sigma35.getAccessories().size() - 1);
        ReturnRecord ret3 = saveReturn(r3, c3, sigma35, staff, t3Ret, ItemCondition.DAMAGED,
                "归还核验缺少前后镜头盖套装，前镜片边缘发现划痕。", false, missingIdx);
        saveDamage(r3, sigma35, ret3, staff, DamageSeverity.MAJOR,
                "归还核验发现对焦环阻尼卡顿、前组镜片边缘镀膜划伤，且缺失镜头盖 1 套，已停借送修。", t3Ret.plusMinutes(5));
        sigma35.setStatus(GearStatus.DAMAGED);

        // 4. 历史已逾期并确认后归还（借用人 苏瑾 -> DJI Mic 2，Reminder 为 ACKNOWLEDGED）
        LocalDateTime t4Created = now.minusDays(4);
        LocalDateTime t4Out = now.minusDays(4).plusHours(2);
        LocalDateTime t4Due = now.minusDays(2).withHour(12).withMinute(0);
        LocalDateTime t4Ret = now.minusDays(2).withHour(19).withMinute(30);
        BorrowRequest r4 = saveRequest(requestNo(seqByDay, t4Created), sujin, mic2,
                "人物专访双人同期声录制",
                t4Out, t4Due, RequestStatus.RETURNED, staff, t4Created.plusMinutes(20), null, t4Created);
        CheckoutRecord c4 = saveCheckout(r4, mic2, staff, t4Out, t4Due, "两发一收配对正常，防风毛衣齐全。", true);
        saveReminder(r4, sujin, mic2, t4Due, t4Due.plusMinutes(30), ReminderStatus.ACKNOWLEDGED);
        saveReturn(r4, c4, mic2, staff, t4Ret, ItemCondition.GOOD, "逾期当晚补还，收音正常。", true, -1);

        // 5. 当前逾期未归还（借用人 张牧野 -> 南光棒灯，Request=OVERDUE，Gear=CHECKED_OUT，Reminder=OPEN）
        LocalDateTime t5Created = now.minusDays(3);
        LocalDateTime t5Out = now.minusDays(3).plusHours(2);
        LocalDateTime t5Due = now.minusHours(14);
        BorrowRequest r5 = saveRequest(requestNo(seqByDay, t5Created), muye, pavotube,
                "实验短片夜间霓虹色彩布光测试",
                t5Out, t5Due, RequestStatus.OVERDUE, staff, t5Created.plusMinutes(15), null, t5Created);
        saveCheckout(r5, pavotube, staff, t5Out, t5Due, "双灯管电量满格，附带控光网格。", true);
        saveReminder(r5, muye, pavotube, t5Due, now.minusHours(13), ReminderStatus.OPEN);
        pavotube.setStatus(GearStatus.CHECKED_OUT);

        // 6. 当前正常借出中（借用人 林晓 -> 佳能 EOS R6，dueAt 在未来）
        LocalDateTime t6Created = now.minusDays(1);
        LocalDateTime t6Out = now.minusDays(1).plusHours(3);
        LocalDateTime t6Due = now.plusDays(2).withHour(18).withMinute(0);
        BorrowRequest req6 = saveRequest(requestNo(seqByDay, t6Created), borrower, r6,
                "学院学术讲座全程活动跟拍与合影记录",
                t6Out, t6Due, RequestStatus.CHECKED_OUT, staff, t6Created.plusMinutes(30), null, t6Created);
        saveCheckout(req6, r6, staff, t6Out, t6Due, "已核对 2 块电池及 64GB 存储卡。", true);
        r6.setStatus(GearStatus.CHECKED_OUT);

        // 7. 已审批待扫码领用（借用人 苏瑾 -> 索尼 FX3，Gear=RESERVED）
        LocalDateTime t7Created = now.minusHours(5);
        saveRequest(requestNo(seqByDay, t7Created), sujin, fx3,
                "毕业作品主片棚内剧情片段分镜拍摄",
                now.plusHours(2), now.plusDays(3).withHour(18).withMinute(0),
                RequestStatus.APPROVED, staff, now.minusHours(4), null, t7Created);
        fx3.setStatus(GearStatus.RESERVED);

        // 8. 待审核 #1（借用人 林晓 -> 索尼 70-200mm GM II，Gear 保持 AVAILABLE）
        LocalDateTime t8Created = now.minusHours(3);
        saveRequest(requestNo(seqByDay, t8Created), borrower, gm70200,
                "校运会开幕式及田径赛事远景特写拍摄",
                now.plusDays(1).withHour(9).withMinute(0), now.plusDays(3).withHour(18).withMinute(0),
                RequestStatus.PENDING, null, null, null, t8Created);

        // 9. 待审核 #2（借用人 张牧野 -> 大疆 RS 4 Pro，Gear 保持 AVAILABLE）
        LocalDateTime t9Created = now.minusHours(2);
        saveRequest(requestNo(seqByDay, t9Created), muye, rs4,
                "毕业微电影一镜到底长镜头移动跟拍",
                now.plusDays(1).withHour(14).withMinute(0), now.plusDays(4).withHour(18).withMinute(0),
                RequestStatus.PENDING, null, null, null, t9Created);

        // 10. 已驳回记录（借用人 沈青 -> 大疆 Mavic 3 Pro，Gear 保持 AVAILABLE）
        LocalDateTime t10Created = now.minusDays(2);
        saveRequest(requestNo(seqByDay, t10Created), shenqing, mavic3,
                "教学楼中庭室内空间环绕航拍",
                now.minusDays(1), now.plusDays(1),
                RequestStatus.REJECTED, admin, t10Created.plusHours(1),
                "教学楼中庭属于室内禁飞区域，请改报室外空旷场地并附指导老师同意说明。", t10Created);

        log.info("Seeded 10 closed-loop borrow workflow records across all statuses");
    }

    private void seedProductionAdmin() {
        if (users.count() > 0) {
            return;
        }
        if (initialAdminPassword.length() < 8) {
            throw new IllegalStateException(
                    "生产模式空库启动必须设置环境变量 INITIAL_ADMIN_PASSWORD（至少 8 位），用于创建初始管理员账号 admin");
        }
        ensureUser("admin", initialAdminPassword, "系统管理员", Role.ADMIN, "");
        log.info("Production bootstrap: created initial admin account (username=admin)");
    }

    private UserAccount ensureUser(String username, String password, String name, Role role, String phone) {
        return users.findByUsername(username).orElseGet(() -> {
            UserAccount user = new UserAccount();
            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setDisplayName(name);
            user.setRole(role);
            user.setPhone(phone);
            user.setEnabled(true);
            return users.saveAndFlush(user);
        });
    }

    private GearItem ensureGear(
            String assetCode,
            String name,
            String category,
            String brand,
            String model,
            String serialNo,
            String location,
            String description,
            String qrToken,
            GearAccessory... accessories) {
        return gearItems.findByAssetCode(assetCode).orElseGet(() -> {
            GearItem gear = new GearItem();
            gear.setAssetCode(assetCode);
            gear.setName(name);
            gear.setCategory(category);
            gear.setBrand(brand);
            gear.setModel(model);
            gear.setSerialNo(serialNo);
            gear.setLocation(location);
            gear.setDescription(description);
            gear.setQrToken(qrToken);
            gear.setStatus(GearStatus.AVAILABLE);
            for (GearAccessory accessory : accessories) {
                accessory.setGearItem(gear);
                gear.getAccessories().add(accessory);
            }
            return gearItems.saveAndFlush(gear);
        });
    }

    private BorrowRequest saveRequest(
            String requestNo,
            UserAccount borrower,
            GearItem gear,
            String purpose,
            LocalDateTime expectedCheckoutAt,
            LocalDateTime expectedReturnAt,
            RequestStatus status,
            UserAccount reviewer,
            LocalDateTime reviewedAt,
            String rejectReason,
            LocalDateTime createdAt) {
        BorrowRequest request = new BorrowRequest();
        request.setRequestNo(requestNo);
        request.setBorrower(borrower);
        request.setGearItem(gear);
        request.setPurpose(purpose);
        request.setExpectedCheckoutAt(expectedCheckoutAt);
        request.setExpectedReturnAt(expectedReturnAt);
        request.setStatus(status);
        request.setReviewer(reviewer);
        request.setReviewedAt(reviewedAt);
        request.setRejectReason(rejectReason);
        request.setCreatedAt(createdAt);
        return requests.saveAndFlush(request);
    }

    private CheckoutRecord saveCheckout(
            BorrowRequest request,
            GearItem gear,
            UserAccount operator,
            LocalDateTime checkedOutAt,
            LocalDateTime dueAt,
            String note,
            boolean complete) {
        CheckoutRecord checkout = new CheckoutRecord();
        checkout.setRequest(request);
        checkout.setGearItem(gear);
        checkout.setOperator(operator);
        checkout.setQrPayload(QrPayloads.of(gear.getQrToken()));
        checkout.setCheckedOutAt(checkedOutAt);
        checkout.setDueAt(dueAt);
        checkout.setNote(note);
        checkout.setAccessoryComplete(complete);
        checkouts.saveAndFlush(checkout);
        saveChecks(CheckPhase.CHECKOUT, checkout, null, gear.getAccessories(), -1);
        return checkout;
    }

    private ReturnRecord saveReturn(
            BorrowRequest request,
            CheckoutRecord checkout,
            GearItem gear,
            UserAccount operator,
            LocalDateTime returnedAt,
            ItemCondition condition,
            String note,
            boolean complete,
            int missingIndex) {
        ReturnRecord ret = new ReturnRecord();
        ret.setRequest(request);
        ret.setCheckout(checkout);
        ret.setGearItem(gear);
        ret.setOperator(operator);
        ret.setQrPayload(QrPayloads.of(gear.getQrToken()));
        ret.setReturnedAt(returnedAt);
        ret.setItemCondition(condition);
        ret.setNote(note);
        ret.setAccessoryComplete(complete);
        returns.saveAndFlush(ret);
        saveChecks(CheckPhase.RETURN, null, ret, gear.getAccessories(), missingIndex);
        return ret;
    }

    private void saveChecks(
            CheckPhase phase,
            CheckoutRecord checkout,
            ReturnRecord ret,
            List<GearAccessory> accessories,
            int missingIndex) {
        List<AccessoryCheck> list = new ArrayList<>();
        for (int i = 0; i < accessories.size(); i++) {
            GearAccessory acc = accessories.get(i);
            int actual = (i == missingIndex) ? 0 : acc.getExpectedQuantity();
            AccessoryCheck check = new AccessoryCheck();
            check.setPhase(phase);
            check.setCheckout(checkout);
            check.setReturnRecord(ret);
            check.setAccessoryId(acc.getId());
            check.setAccessoryType(acc.getAccessoryType());
            check.setAccessoryName(acc.getName());
            check.setExpectedQuantity(acc.getExpectedQuantity());
            check.setActualQuantity(actual);
            check.setMatched(actual == acc.getExpectedQuantity());
            list.add(check);
        }
        accessoryChecks.saveAll(list);
    }

    private void saveReminder(
            BorrowRequest request,
            UserAccount borrower,
            GearItem gear,
            LocalDateTime dueAt,
            LocalDateTime remindedAt,
            ReminderStatus status) {
        OverdueReminder reminder = new OverdueReminder();
        reminder.setRequest(request);
        reminder.setBorrower(borrower);
        reminder.setGearItem(gear);
        reminder.setDueAt(dueAt);
        reminder.setRemindedAt(remindedAt);
        reminder.setStatus(status);
        reminder.setMessage("器材「" + gear.getName() + "」（" + gear.getAssetCode()
                + "）已超过应还时间 " + dueAt.format(REMINDER_TIME) + "，请尽快归还。");
        reminders.save(reminder);
    }

    private void saveDamage(
            BorrowRequest request,
            GearItem gear,
            ReturnRecord returnRecord,
            UserAccount reporter,
            DamageSeverity severity,
            String description,
            LocalDateTime createdAt) {
        DamageRecord damage = new DamageRecord();
        damage.setRequest(request);
        damage.setGearItem(gear);
        damage.setReturnRecord(returnRecord);
        damage.setReporter(reporter);
        damage.setSeverity(severity);
        damage.setDescription(description);
        damage.setCreatedAt(createdAt);
        damages.save(damage);
    }

    private static String requestNo(Map<LocalDate, Integer> seqByDay, LocalDateTime time) {
        LocalDate day = time.toLocalDate();
        int seq = seqByDay.merge(day, 1, Integer::sum);
        return "BR" + day.format(NO_DATE) + String.format("%04d", seq);
    }

    private static GearAccessory accessory(AccessoryType type, String name, int quantity) {
        GearAccessory accessory = new GearAccessory();
        accessory.setAccessoryType(type);
        accessory.setName(name);
        accessory.setExpectedQuantity(quantity);
        return accessory;
    }
}
