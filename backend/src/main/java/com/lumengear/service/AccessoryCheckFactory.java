package com.lumengear.service;

import com.lumengear.domain.AccessoryCheck;
import com.lumengear.domain.CheckPhase;
import com.lumengear.domain.GearAccessory;
import com.lumengear.dto.ApiModels.AccessoryActual;
import com.lumengear.support.BusinessException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class AccessoryCheckFactory {

    private AccessoryCheckFactory() {
    }

    public static List<AccessoryCheck> build(CheckPhase phase, List<GearAccessory> expected, List<AccessoryActual> actuals) {
        Map<Long, Integer> actualMap = new HashMap<>();
        for (AccessoryActual actual : actuals) {
            if (actualMap.put(actual.accessoryId(), actual.actualQuantity()) != null) {
                throw BusinessException.badRequest("配件核对有重复项");
            }
        }
        Set<Long> expectedIds = expected.stream().map(GearAccessory::getId).collect(Collectors.toSet());
        if (!expectedIds.equals(actualMap.keySet())) {
            throw BusinessException.badRequest("请核对全部配件后再提交");
        }
        List<AccessoryCheck> checks = new ArrayList<>();
        for (GearAccessory accessory : expected) {
            int actualQuantity = actualMap.get(accessory.getId());
            AccessoryCheck check = new AccessoryCheck();
            check.setPhase(phase);
            check.setAccessoryId(accessory.getId());
            check.setAccessoryType(accessory.getAccessoryType());
            check.setAccessoryName(accessory.getName());
            check.setExpectedQuantity(accessory.getExpectedQuantity());
            check.setActualQuantity(actualQuantity);
            check.setMatched(actualQuantity == accessory.getExpectedQuantity());
            checks.add(check);
        }
        return checks;
    }

    public static boolean complete(List<AccessoryCheck> checks) {
        return checks.stream().allMatch(AccessoryCheck::isMatched);
    }
}
