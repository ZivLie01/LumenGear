package com.lumengear.seed;

import com.lumengear.domain.AccessoryType;
import com.lumengear.domain.GearAccessory;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.Role;
import com.lumengear.domain.UserAccount;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.repo.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserAccountRepository users;
    private final GearItemRepository gearItems;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemo;
    private final String initialAdminPassword;

    public DataSeeder(
            UserAccountRepository users,
            GearItemRepository gearItems,
            PasswordEncoder passwordEncoder,
            @Value("${lumengear.seed.demo:true}") boolean seedDemo,
            @Value("${lumengear.seed.initial-admin-password:}") String initialAdminPassword) {
        this.users = users;
        this.gearItems = gearItems;
        this.passwordEncoder = passwordEncoder;
        this.seedDemo = seedDemo;
        this.initialAdminPassword = initialAdminPassword == null ? "" : initialAdminPassword.trim();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedDemo) {
            seedProductionAdmin();
            return;
        }
        if (!users.existsByUsername("admin")) {
            user("admin", "admin123", "陈予", Role.ADMIN, "13800000001");
            user("staff", "staff123", "周衡", Role.STAFF, "13800000002");
            user("borrower", "borrower123", "林晓", Role.BORROWER, "13800000003");
            log.info("Seeded accounts admin, staff, borrower");
        }
        if (gearItems.count() == 0) {
            gear("LG-CAM-001", "索尼 A7M4 套机", "机身套装", "索尼", "ILCE-7M4", "SN-A7M4-001",
                    "器材柜 A-01", "社团外拍常用机身，含常用变焦镜头。", "lg-seed-a7m4",
                    accessory(AccessoryType.LENS, "索尼 FE 24-70mm F2.8 GM II", 1),
                    accessory(AccessoryType.BATTERY, "索尼 NP-FZ100", 2),
                    accessory(AccessoryType.MEMORY_CARD, "128GB SD 存储卡", 2));
            gear("LG-CAM-002", "佳能 EOS R6", "机身套装", "佳能", "EOS R6", "SN-R6-002",
                    "器材柜 A-02", "活动跟拍机身，配标准变焦镜头。", "lg-seed-r6",
                    accessory(AccessoryType.LENS, "佳能 RF 24-105mm F4", 1),
                    accessory(AccessoryType.BATTERY, "佳能 LP-E6NH", 2),
                    accessory(AccessoryType.MEMORY_CARD, "64GB SD 存储卡", 1));
            gear("LG-CAM-003", "富士 X-T5", "机身套装", "富士", "X-T5", "SN-XT5-003",
                    "器材柜 B-01", "人像与静物拍摄机身。", "lg-seed-xt5",
                    accessory(AccessoryType.LENS, "富士 XF 33mm F1.4 R LM WR", 1),
                    accessory(AccessoryType.BATTERY, "富士 NP-W235", 1),
                    accessory(AccessoryType.MEMORY_CARD, "128GB SD 存储卡", 1));
            log.info("Seeded gear LG-CAM-001, LG-CAM-002, LG-CAM-003");
        }
    }

    private void seedProductionAdmin() {
        if (users.count() > 0) {
            return;
        }
        if (initialAdminPassword.length() < 8) {
            throw new IllegalStateException(
                    "生产模式空库启动必须设置环境变量 INITIAL_ADMIN_PASSWORD（至少 8 位），用于创建初始管理员账号 admin");
        }
        user("admin", initialAdminPassword, "系统管理员", Role.ADMIN, "");
        log.info("Production bootstrap: created initial admin account (username=admin)");
    }

    private void user(String username, String password, String name, Role role, String phone) {
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(name);
        user.setRole(role);
        user.setPhone(phone);
        user.setEnabled(true);
        users.save(user);
    }

    private void gear(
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
        gearItems.save(gear);
    }

    private static GearAccessory accessory(AccessoryType type, String name, int quantity) {
        GearAccessory accessory = new GearAccessory();
        accessory.setAccessoryType(type);
        accessory.setName(name);
        accessory.setExpectedQuantity(quantity);
        return accessory;
    }
}
