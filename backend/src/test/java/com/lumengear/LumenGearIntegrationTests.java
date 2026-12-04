package com.lumengear;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lumengear.domain.CheckoutRecord;
import com.lumengear.repo.CheckoutRecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LumenGearIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CheckoutRecordRepository checkoutRecords;

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    @Test
    void roleAccessControlIsEnforced() throws Exception {
        mockMvc.perform(get("/api/gear"))
                .andExpect(status().isUnauthorized());

        String borrowerToken = login("borrower", "borrower123");
        String staffToken = login("staff", "staff123");
        String adminToken = login("admin", "admin123");

        // BORROWER can browse gear, but cannot access admin or staff management APIs
        mockMvc.perform(get("/api/gear").header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/stats/overview").header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/damage-records").header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/overdue-reminders/scan").header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/checkout/preview")
                        .header("Authorization", "Bearer " + borrowerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("payload", "LUMENGEAR:GEAR:any"))))
                .andExpect(status().isForbidden());

        // STAFF can access damage records & overdue scan, but cannot manage users/stats or submit borrower applications
        mockMvc.perform(get("/api/damage-records").header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/stats/overview").header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/borrow-requests")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gearItemId", 1,
                                "purpose", "工作人员误操作",
                                "expectedCheckoutAt", LocalDateTime.now().plusHours(1).toString(),
                                "expectedReturnAt", LocalDateTime.now().plusDays(1).toString()))))
                .andExpect(status().isForbidden());

        // ADMIN can access users and overview stats
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/stats/overview").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gearTotal").isNumber());
    }

    @Test
    void fullBorrowCheckoutOverdueReturnDamageLoop() throws Exception {
        String adminToken = login("admin", "admin123");
        String staffToken = login("staff", "staff123");
        String borrowerToken = login("borrower", "borrower123");

        // 1. Admin creates a gear item with 2 accessories
        MvcResult createGearRes = mockMvc.perform(post("/api/gear")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "assetCode", "LG-TEST-001",
                                "name", "Sony FX3 测试电影机",
                                "category", "电影机",
                                "brand", "Sony",
                                "model", "ILME-FX3",
                                "serialNo", "SN-FX3-TEST-01",
                                "location", "测试器材柜 A1",
                                "description", "自动化集成测试专用机身",
                                "accessories", List.of(
                                        Map.of("accessoryType", "BATTERY", "name", "NP-FZ100 电池", "expectedQuantity", 2),
                                        Map.of("accessoryType", "MEMORY_CARD", "name", "CFexpress Type A 160G", "expectedQuantity", 1))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetCode").value("LG-TEST-001"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andReturn();

        JsonNode gearNode = objectMapper.readTree(createGearRes.getResponse().getContentAsString());
        long gearId = gearNode.get("id").asLong();
        String qrPayload = gearNode.get("qrPayload").asText();
        assertThat(qrPayload).startsWith("LUMENGEAR:GEAR:");
        long acc1Id = gearNode.get("accessories").get(0).get("id").asLong();
        long acc2Id = gearNode.get("accessories").get(1).get("id").asLong();

        // 2. Verify QR PNG generation returns a valid PNG image
        MvcResult qrRes = mockMvc.perform(get("/api/gear/{id}/qr.png", gearId)
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn();
        byte[] pngBytes = qrRes.getResponse().getContentAsByteArray();
        assertThat(pngBytes.length).isGreaterThan(100);
        assertThat(pngBytes[0]).isEqualTo((byte) 0x89);
        assertThat(pngBytes[1]).isEqualTo((byte) 0x50);
        assertThat(pngBytes[2]).isEqualTo((byte) 0x4E);
        assertThat(pngBytes[3]).isEqualTo((byte) 0x47);

        // 3. Borrower submits borrow request
        LocalDateTime checkoutAt = LocalDateTime.now().plusHours(1).withNano(0);
        LocalDateTime returnAt = LocalDateTime.now().plusDays(2).withNano(0);
        MvcResult applyRes = mockMvc.perform(post("/api/borrow-requests")
                        .header("Authorization", "Bearer " + borrowerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gearItemId", gearId,
                                "purpose", "毕业短片外景测试拍摄",
                                "expectedCheckoutAt", checkoutAt.toString(),
                                "expectedReturnAt", returnAt.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        long requestId = objectMapper.readTree(applyRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Staff approves request -> APPROVED, gear -> RESERVED
        mockMvc.perform(post("/api/borrow-requests/{id}/approve", requestId)
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mockMvc.perform(get("/api/gear/{id}", gearId)
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"));

        // 5. Staff scans QR to preview checkout and completes checkout with accessory checks
        mockMvc.perform(post("/api/checkout/preview")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("payload", qrPayload))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId))
                .andExpect(jsonPath("$.gear.assetCode").value("LG-TEST-001"));

        mockMvc.perform(post("/api/checkout")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "payload", qrPayload,
                                "requestId", requestId,
                                "note", "测试扫码领用完好",
                                "accessories", List.of(
                                        Map.of("accessoryId", acc1Id, "actualQuantity", 2),
                                        Map.of("accessoryId", acc2Id, "actualQuantity", 1))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHECKED_OUT"))
                .andExpect(jsonPath("$.checkout.accessoryComplete").value(true));

        // 6. Simulate overdue dueAt -> Staff triggers overdue scan -> Reminder created -> Borrower acknowledges
        CheckoutRecord checkoutRecord = checkoutRecords.findByRequestId(requestId).orElseThrow();
        checkoutRecord.setDueAt(LocalDateTime.now().minusHours(3));
        checkoutRecords.saveAndFlush(checkoutRecord);

        mockMvc.perform(post("/api/overdue-reminders/scan")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/borrow-requests/{id}", requestId)
                        .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OVERDUE"));

        MvcResult reminderListRes = mockMvc.perform(get("/api/overdue-reminders")
                        .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode reminders = objectMapper.readTree(reminderListRes.getResponse().getContentAsString());
        Long reminderId = null;
        for (JsonNode r : reminders) {
            if (r.get("requestId").asLong() == requestId) {
                reminderId = r.get("id").asLong();
                break;
            }
        }
        assertThat(reminderId).isNotNull();

        mockMvc.perform(post("/api/overdue-reminders/{id}/acknowledge", reminderId)
                        .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));

        // 7. Staff scans QR to preview return and returns with DAMAGED condition
        mockMvc.perform(post("/api/returns/preview")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("payload", qrPayload))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId))
                .andExpect(jsonPath("$.requestStatus").value("OVERDUE"));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "payload", qrPayload,
                                "requestId", requestId,
                                "itemCondition", "DAMAGED",
                                "damageSeverity", "MAJOR",
                                "damageDescription", "机身热靴接口轻微变形",
                                "note", "归还核验发现损坏",
                                "accessories", List.of(
                                        Map.of("accessoryId", acc1Id, "actualQuantity", 2),
                                        Map.of("accessoryId", acc2Id, "actualQuantity", 1))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.returnRecord.itemCondition").value("DAMAGED"))
                .andExpect(jsonPath("$.damages[0].severity").value("MAJOR"));

        // 8. Verify gear is now DAMAGED and damage record appears in list
        mockMvc.perform(get("/api/gear/{id}", gearId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DAMAGED"));

        mockMvc.perform(get("/api/damage-records")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.assetCode == 'LG-TEST-001')]").isNotEmpty());
    }

    @Test
    void borrowRequestCancelAndRejectWorkflows() throws Exception {
        String adminToken = login("admin", "admin123");
        String staffToken = login("staff", "staff123");
        String borrowerToken = login("borrower", "borrower123");

        MvcResult createGearRes = mockMvc.perform(post("/api/gear")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "assetCode", "LG-TEST-002",
                                "name", "Aputure 600d 测试灯光",
                                "category", "灯光",
                                "brand", "Aputure",
                                "model", "LS 600d Pro",
                                "location", "测试灯光区 B2",
                                "accessories", List.of(
                                        Map.of("accessoryType", "OTHER", "name", "标准反光罩", "expectedQuantity", 1))))))
                .andExpect(status().isOk())
                .andReturn();
        long gearId = objectMapper.readTree(createGearRes.getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> applyPayload = Map.of(
                "gearItemId", gearId,
                "purpose", "影棚布光演练",
                "expectedCheckoutAt", LocalDateTime.now().plusHours(2).withNano(0).toString(),
                "expectedReturnAt", LocalDateTime.now().plusDays(1).withNano(0).toString());

        // Borrower creates and cancels
        MvcResult firstReq = mockMvc.perform(post("/api/borrow-requests")
                        .header("Authorization", "Bearer " + borrowerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyPayload)))
                .andExpect(status().isOk())
                .andReturn();
        long firstReqId = objectMapper.readTree(firstReq.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/borrow-requests/{id}/cancel", firstReqId)
                        .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Borrower creates again and Staff rejects
        MvcResult secondReq = mockMvc.perform(post("/api/borrow-requests")
                        .header("Authorization", "Bearer " + borrowerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyPayload)))
                .andExpect(status().isOk())
                .andReturn();
        long secondReqId = objectMapper.readTree(secondReq.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/borrow-requests/{id}/reject", secondReqId)
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "档期与实训课冲突"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectReason").value("档期与实训课冲突"));

        // Gear remains AVAILABLE
        mockMvc.perform(get("/api/gear/{id}", gearId)
                        .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }
}
