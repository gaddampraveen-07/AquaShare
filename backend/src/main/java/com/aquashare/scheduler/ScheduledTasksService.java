package com.aquashare.scheduler;

import com.aquashare.algorithm.EmergencyPriorityService;
import com.aquashare.entity.Apartment;
import com.aquashare.entity.SharedOrder;
import com.aquashare.entity.TankerBooking;
import com.aquashare.enums.BookingStatus;
import com.aquashare.enums.SharedOrderStatus;
import com.aquashare.repository.*;
import com.aquashare.service.NotificationService;
import com.aquashare.service.WaterPredictionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ScheduledTasksService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasksService.class);

    private final ApartmentRepository apartmentRepository;
    private final WaterPredictionService predictionService;
    private final EmergencyPriorityService priorityService;
    private final SharedOrderRepository sharedOrderRepository;
    private final TankerBookingRepository bookingRepository;
    private final DeliveryVerificationRepository verificationRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final NotificationService notificationService;

    public ScheduledTasksService(ApartmentRepository apartmentRepository,
                                 WaterPredictionService predictionService,
                                 EmergencyPriorityService priorityService,
                                 SharedOrderRepository sharedOrderRepository,
                                 TankerBookingRepository bookingRepository,
                                 DeliveryVerificationRepository verificationRepository,
                                 PasswordResetTokenRepository passwordResetTokenRepository,
                                 NotificationService notificationService) {
        this.apartmentRepository = apartmentRepository;
        this.predictionService = predictionService;
        this.priorityService = priorityService;
        this.sharedOrderRepository = sharedOrderRepository;
        this.bookingRepository = bookingRepository;
        this.verificationRepository = verificationRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.notificationService = notificationService;
    }

    // 1. Water shortage prediction every 15 minutes
    @Scheduled(cron = "0 */15 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void recalculateWaterPredictions() {
        List<Apartment> apartments = apartmentRepository.findAll();
        for (Apartment apt : apartments) {
            try {
                predictionService.calculateAndSavePrediction(apt.getId(), true);
            } catch (Exception ex) {
                log.warn("Prediction skipped for apartment {}: {}", apt.getId(), ex.getMessage());
            }
        }
    }

    // 2. Emergency booking priority recalculation every 5 minutes
    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void recalculateEmergencyPriorities() {
        int updated = priorityService.recalculateAllPendingPriorities();
        if (updated > 0) {
            log.debug("Recalculated priority scores for {} pending bookings", updated);
        }
    }

    // 3. Expired shared order processing (every 10 minutes)
    @Scheduled(cron = "0 */10 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void expireOpenSharedOrders() {
        List<SharedOrder> expired = sharedOrderRepository
                .findByStatusAndExpiresAtBefore(SharedOrderStatus.OPEN, Instant.now());
        for (SharedOrder order : expired) {
            order.setStatus(SharedOrderStatus.EXPIRED);
            sharedOrderRepository.save(order);
            notificationService.createAndSend(
                    order.getInitiatorApartment().getManager().getId(),
                    order.getInitiatorApartment(),
                    "Shared Order Expired: " + order.getOrderCode(),
                    "Shared order expired before confirmation.",
                    "SHARED_ORDER_EXPIRED", "WARNING", "SO_EXP_" + order.getId());
        }
    }

    // 4 & 5. Upcoming delivery reminders & delivery delay detection (every 10 minutes)
    @Scheduled(cron = "0 */10 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void checkUpcomingAndDelayedDeliveries() {
        Instant now = Instant.now();
        Instant oneHourAhead = now.plus(1, ChronoUnit.HOURS);

        List<TankerBooking> active = bookingRepository.findByStatusIn(List.of(
                BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED,
                BookingStatus.DISPATCHED, BookingStatus.IN_TRANSIT));

        for (TankerBooking b : active) {
            if (b.getScheduledDeliveryTime().isAfter(now) && b.getScheduledDeliveryTime().isBefore(oneHourAhead)) {
                notificationService.createAndSend(
                        b.getApartment().getManager().getId(), b.getApartment(),
                        "Upcoming Tanker Delivery: " + b.getBookingCode(),
                        "Your " + b.getRequestedQuantityLitres() + "L tanker is scheduled within the next hour.",
                        "DELIVERY_REMINDER", "INFO", "REMINDER_" + b.getId());
            } else if (b.getScheduledDeliveryTime().plus(30, ChronoUnit.MINUTES).isBefore(now)) {
                notificationService.createAndSend(
                        b.getApartment().getManager().getId(), b.getApartment(),
                        "Tanker Delivery Delay Alert: " + b.getBookingCode(),
                        "Delivery is running past its scheduled time. Current status: " + b.getStatus(),
                        "DELIVERY_DELAY", "WARNING", "DELAY_" + b.getId());
            }
        }
    }

    // 6 & 7. Expired OTP and password reset token cleanup (hourly)
    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void cleanupExpiredTokens() {
        Instant cutoff = Instant.now();
        int otps = verificationRepository.deleteExpiredUnverified(cutoff);
        int resets = passwordResetTokenRepository.deleteExpiredOrUsed(cutoff);
        if (otps > 0 || resets > 0) {
            log.info("Cleaned up {} expired OTPs and {} expired/used password reset tokens", otps, resets);
        }
    }

    // 8. Daily water consumption summary generation (23:55 IST)
    @Scheduled(cron = "0 55 23 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void generateDailyConsumptionSummaries() {
        log.info("Daily water consumption summary check executed at Asia/Kolkata end-of-day");
        recalculateWaterPredictions();
    }

    // 9. Monthly expenditure summary generation (1st of month 08:00 IST)
    @Scheduled(cron = "0 0 8 1 * *", zone = "Asia/Kolkata")
    @Transactional
    public void generateMonthlyExpenditureSummaries() {
        for (Apartment apt : apartmentRepository.findAll()) {
            notificationService.createAndSend(
                    apt.getManager().getId(), apt,
                    "Monthly Water Expenditure Summary Ready",
                    "Your monthly water expenditure and analytics report is available in the Analytics & Expenses dashboard.",
                    "MONTHLY_SUMMARY", "INFO", "MONTHLY_SUMMARY_" + apt.getId());
        }
    }
}
