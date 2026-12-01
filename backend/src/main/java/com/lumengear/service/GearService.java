package com.lumengear.service;

import com.lumengear.domain.GearAccessory;
import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import com.lumengear.domain.Role;
import com.lumengear.dto.ApiModels.AccessoryInput;
import com.lumengear.dto.ApiModels.GearRequest;
import com.lumengear.dto.ApiModels.GearUpdateRequest;
import com.lumengear.dto.ApiModels.GearView;
import com.lumengear.repo.GearItemRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.support.BusinessException;
import com.lumengear.support.QrImages;
import com.lumengear.support.QrPayloads;
import com.lumengear.support.Texts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class GearService {

    private final GearItemRepository gearItems;
    private final ViewMapper views;

    public GearService(GearItemRepository gearItems, ViewMapper views) {
        this.gearItems = gearItems;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public List<GearView> list(String keyword, GearStatus status) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        boolean borrower = CurrentUser.require().getRole() == Role.BORROWER;
        return gearItems.findAllWithAccessories().stream()
                .filter(gear -> !borrower || gear.getStatus() != GearStatus.RETIRED)
                .filter(gear -> status == null || gear.getStatus() == status)
                .filter(gear -> key.isEmpty()
                        || contains(gear.getName(), key)
                        || contains(gear.getAssetCode(), key)
                        || contains(gear.getBrand(), key)
                        || contains(gear.getModel(), key))
                .map(views::gear)
                .toList();
    }

    @Transactional(readOnly = true)
    public GearView get(Long id) {
        return views.gear(require(id));
    }

    @Transactional
    public GearView create(GearRequest request) {
        String assetCode = request.assetCode().trim();
        if (!assetCode.matches("[A-Za-z0-9][A-Za-z0-9\\-]{1,63}")) {
            throw BusinessException.badRequest("器材编号只能包含字母、数字和短横线");
        }
        if (gearItems.existsByAssetCode(assetCode)) {
            throw BusinessException.badRequest("器材编号已存在");
        }
        GearItem gear = new GearItem();
        gear.setAssetCode(assetCode);
        gear.setQrToken(UUID.randomUUID().toString().replace("-", ""));
        gear.setStatus(GearStatus.AVAILABLE);
        apply(gear, request.name(), request.category(), request.brand(), request.model(), request.serialNo(),
                request.location(), request.description(), request.accessories());
        return views.gear(gearItems.saveAndFlush(gear));
    }

    @Transactional
    public GearView update(Long id, GearUpdateRequest request) {
        GearItem gear = gearItems.lockById(id).orElseThrow(() -> BusinessException.notFound("器材不存在"));
        if (gear.getStatus() == GearStatus.RESERVED || gear.getStatus() == GearStatus.CHECKED_OUT) {
            throw BusinessException.badRequest("器材正在预约或借出中，不能修改档案");
        }
        apply(gear, request.name(), request.category(), request.brand(), request.model(), request.serialNo(),
                request.location(), request.description(), request.accessories());
        return views.gear(gearItems.saveAndFlush(gear));
    }

    @Transactional
    public GearView changeStatus(Long id, GearStatus status) {
        GearItem gear = gearItems.lockById(id).orElseThrow(() -> BusinessException.notFound("器材不存在"));
        if (gear.getStatus() == GearStatus.RESERVED || gear.getStatus() == GearStatus.CHECKED_OUT) {
            throw BusinessException.badRequest("器材正在预约或借出中，不能直接改状态");
        }
        if (status != GearStatus.AVAILABLE && status != GearStatus.DAMAGED && status != GearStatus.RETIRED) {
            throw BusinessException.badRequest("只能改为在库、损坏待修或停用");
        }
        gear.setStatus(status);
        return views.gear(gear);
    }

    @Transactional(readOnly = true)
    public byte[] qrPng(Long id) {
        GearItem gear = require(id);
        return QrImages.png(QrPayloads.of(gear.getQrToken()), 320);
    }

    private GearItem require(Long id) {
        return gearItems.findDetailedById(id).orElseThrow(() -> BusinessException.notFound("器材不存在"));
    }

    private void apply(
            GearItem gear,
            String name,
            String category,
            String brand,
            String model,
            String serialNo,
            String location,
            String description,
            List<AccessoryInput> accessories) {
        gear.setName(name.trim());
        gear.setCategory(category.trim());
        gear.setBrand(Texts.blankToNull(brand));
        gear.setModel(Texts.blankToNull(model));
        gear.setSerialNo(Texts.blankToNull(serialNo));
        gear.setLocation(Texts.blankToNull(location));
        gear.setDescription(Texts.blankToNull(description));
        gear.getAccessories().clear();
        for (AccessoryInput input : accessories) {
            GearAccessory accessory = new GearAccessory();
            accessory.setGearItem(gear);
            accessory.setAccessoryType(input.accessoryType());
            accessory.setName(input.name().trim());
            accessory.setExpectedQuantity(input.expectedQuantity());
            gear.getAccessories().add(accessory);
        }
    }

    private static boolean contains(String value, String key) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(key);
    }
}
