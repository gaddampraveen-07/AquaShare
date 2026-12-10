package com.aquashare;

import com.aquashare.entity.DeliveryVerification;
import com.aquashare.entity.Notification;
import com.aquashare.repository.DeliveryVerificationRepository;
import com.aquashare.repository.ExpenseRepository;
import com.aquashare.repository.NotificationRepository;
import com.aquashare.repository.WaterTankRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AquaShareIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private WaterTankRepository tankRepository;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private DeliveryVerificationRepository verificationRepository;
    @Autowired private com.aquashare.repository.TankerBookingRepository bookingRepository;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of("email", email, "password", password));
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void authenticationAndAuthorizationRulesEnforced() throws Exception {
        // 1. Successful registration
        String regJson = """
            {
              "fullName": "Test Manager",
              "email": "new.manager@aquashare.in",
              "mobileNumber": "9888877771",
              "password": "Password@123",
              "role": "APARTMENT_MANAGER"
            }
            """;
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(regJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        // 2. Duplicate email rejected
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(regJson))
                .andExpect(status().isConflict());

        // 3. Public Admin registration blocked
        String adminReg = """
            {
              "fullName": "Fake Admin",
              "email": "fake.admin@aquashare.in",
              "mobileNumber": "9888877772",
              "password": "Password@123",
              "role": "ADMIN"
            }
            """;
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(adminReg))
                .andExpect(status().isForbidden());

        // 4. Invalid login rejected
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"manager.jubilee@aquashare.in\",\"password\":\"WrongPass\"}"))
                .andExpect(status().isUnauthorized());

        // 5. Unauthorized role access & Cross-apartment isolation
        String residentToken = loginAndGetToken("resident1@aquashare.in", "AquaShare@123");
        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/apartments/2/tanks").header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isForbidden());

        String gachibowliMgrToken = loginAndGetToken("manager.gachibowli@aquashare.in", "AquaShare@123");
        mockMvc.perform(get("/api/apartments/1/dashboard").header("Authorization", "Bearer " + gachibowliMgrToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void tankCapacityValidationAndSharedOrderValidation() throws Exception {
        String mgrToken = loginAndGetToken("manager.gachibowli@aquashare.in", "AquaShare@123");

        // Tank reading exceeding capacity -> 400
        mockMvc.perform(post("/api/tanks/2/readings")
                        .header("Authorization", "Bearer " + mgrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"levelLitres\": 999999}"))
                .andExpect(status().isBadRequest());

        // Tank reading negative -> 400
        mockMvc.perform(post("/api/tanks/2/readings")
                        .header("Authorization", "Bearer " + mgrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"levelLitres\": -10}"))
                .andExpect(status().isBadRequest());

        // Shared order join exceeding 20,000L combined capacity -> 400
        mockMvc.perform(post("/api/shared-orders/1/join")
                        .header("Authorization", "Bearer " + mgrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apartmentId\": 2, \"requestedLitres\": 15000}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completeHyderabadEmergencyShortageToOtpDeliveryWorkflow() throws Exception {
        String mgrToken = loginAndGetToken("manager.jubilee@aquashare.in", "AquaShare@123");
        String supToken = loginAndGetToken("supplier.deccan@aquashare.in", "AquaShare@123");
        String drvToken = loginAndGetToken("driver1@aquashare.in", "AquaShare@123");

        // 1. Verify Jubilee Crest prediction is CRITICAL (4.0 hrs)
        mockMvc.perform(get("/api/apartments/1/prediction").header("Authorization", "Bearer " + mgrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskLevel").value("CRITICAL"));

        // 2. Smart allocation recommends suppliers
        mockMvc.perform(get("/api/tankers/recommendations?apartmentId=1&requiredLitres=5000&emergency=true")
                        .header("Authorization", "Bearer " + mgrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].supplierId").isNumber());

        // 3. Manager books emergency 5000L tanker (Tanker #1 of Supplier #1)
        Instant deliveryTime = Instant.now().plus(3, ChronoUnit.HOURS);
        String bookingReq = String.format("""
            {
              "apartmentId": 1,
              "supplierId": 1,
              "tankerId": 1,
              "requestedQuantityLitres": 5000,
              "scheduledDeliveryTime": "%s",
              "notes": "Urgent Jubilee Crest refill"
            }
            """, deliveryTime.toString());

        MvcResult bookingRes = mockMvc.perform(post("/api/bookings/emergency")
                        .header("Authorization", "Bearer " + mgrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingReq))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("EMERGENCY"))
                .andReturn();

        Long bookingId = objectMapper.readTree(bookingRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Concurrent/overlapping tanker booking on same tanker #1 is rejected (409 Conflict)
        String gachibowliToken = loginAndGetToken("manager.gachibowli@aquashare.in", "AquaShare@123");
        String overlapReq = String.format("""
            {
              "apartmentId": 2,
              "supplierId": 1,
              "tankerId": 1,
              "requestedQuantityLitres": 5000,
              "scheduledDeliveryTime": "%s"
            }
            """, deliveryTime.toString());
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + gachibowliToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overlapReq))
                .andExpect(status().isConflict());

        // 5. Invalid status transition (PENDING -> DELIVERED) rejected
        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .header("Authorization", "Bearer " + supToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DELIVERED\"}"))
                .andExpect(status().isBadRequest());

        // 6. Supplier accepts & assigns driver #1
        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .header("Authorization", "Bearer " + supToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"ACCEPTED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/bookings/" + bookingId + "/assign-driver")
                        .header("Authorization", "Bearer " + supToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRIVER_ASSIGNED"));

        // 7. Driver transitions: DISPATCHED -> IN_TRANSIT -> ARRIVED
        for (String st : List.of("DISPATCHED", "IN_TRANSIT", "ARRIVED")) {
            mockMvc.perform(patch("/api/driver/deliveries/" + bookingId + "/status")
                            .header("Authorization", "Bearer " + drvToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\": \"" + st + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(st));
        }

        // 8. Driver triggers OTP generation -> OTP delivered to Manager notification
        mockMvc.perform(post("/api/deliveries/" + bookingId + "/generate-otp")
                        .header("Authorization", "Bearer " + drvToken))
                .andExpect(status().isOk());

        List<Notification> mgrNotifs = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(2L, org.springframework.data.domain.Pageable.unpaged()).getContent();
        String otpMsg = mgrNotifs.stream()
                .filter(n -> "DELIVERY_OTP".equals(n.getCategory()))
                .findFirst()
                .map(Notification::getMessage)
                .orElseThrow();
        Matcher m = Pattern.compile("\\b(\\d{6})\\b").matcher(otpMsg);
        assertTrue(m.find(), "6-digit OTP should be present in manager notification");
        String otp = m.group(1);

        // 9. Invalid OTP fails
        mockMvc.perform(post("/api/deliveries/" + bookingId + "/verify-otp")
                        .header("Authorization", "Bearer " + drvToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otp\": \"000000\", \"actualDeliveredLitres\": 5000}"))
                .andExpect(status().isBadRequest());

        // 10. Valid OTP verifies delivery, updates tank inventory (2000 + 5000 = 7000L), creates expense & receipt
        mockMvc.perform(post("/api/deliveries/" + bookingId + "/verify-otp")
                        .header("Authorization", "Bearer " + drvToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otp\": \"" + otp + "\", \"actualDeliveredLitres\": 5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.receiptNumber").isNotEmpty());

        BigDecimal updatedLevel = tankRepository.findById(1L).orElseThrow().getCurrentLevelLitres();
        assertEquals(0, new BigDecimal("7000.00").compareTo(updatedLevel));
        assertTrue(expenseRepository.existsByBookingId(bookingId));

        // 11. Repeated verification cannot double-increment inventory or expenses
        mockMvc.perform(post("/api/deliveries/" + bookingId + "/verify-otp")
                        .header("Authorization", "Bearer " + drvToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otp\": \"" + otp + "\", \"actualDeliveredLitres\": 5000}"))
                .andExpect(status().isConflict());

        // 12. Expired OTP verification rejected (400 Bad Request)
        DeliveryVerification dv = verificationRepository.findByBookingId(bookingId).orElseThrow();
        dv.setVerified(false);
        dv.setOtpExpiresAt(Instant.now().minus(1, ChronoUnit.MINUTES));
        verificationRepository.save(dv);
        // Reset booking status temporarily in test to isolate expiry check
        var bookingEntity = bookingRepository.findById(bookingId).orElseThrow();
        bookingEntity.setStatus(com.aquashare.enums.BookingStatus.ARRIVED);
        bookingRepository.save(bookingEntity);

        mockMvc.perform(post("/api/deliveries/" + bookingId + "/verify-otp")
                        .header("Authorization", "Bearer " + drvToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otp\": \"" + otp + "\", \"actualDeliveredLitres\": 5000}"))
                .andExpect(status().isBadRequest());
    }
}
