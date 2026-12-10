package com.aquashare.service;

import com.aquashare.dto.response.AuthResponse;
import com.aquashare.dto.response.BookingResponses.SupplierDto;
import com.aquashare.entity.*;
import com.aquashare.enums.ApprovalStatus;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final TankerSupplierRepository supplierRepository;
    private final TankerRepository tankerRepository;
    private final TankerBookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final AuditLogRepository auditLogRepository;
    private final SystemSettingRepository settingRepository;
    private final AuthService authService;
    private final SupplierService supplierService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    public AdminService(UserRepository userRepository,
                        ApartmentRepository apartmentRepository,
                        TankerSupplierRepository supplierRepository,
                        TankerRepository tankerRepository,
                        TankerBookingRepository bookingRepository,
                        PaymentRepository paymentRepository,
                        AuditLogRepository auditLogRepository,
                        SystemSettingRepository settingRepository,
                        AuthService authService,
                        SupplierService supplierService,
                        NotificationService notificationService,
                        AuditService auditService,
                        SecurityUtils securityUtils) {
        this.userRepository = userRepository;
        this.apartmentRepository = apartmentRepository;
        this.supplierRepository = supplierRepository;
        this.tankerRepository = tankerRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.auditLogRepository = auditLogRepository;
        this.settingRepository = settingRepository;
        this.authService = authService;
        this.supplierService = supplierService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard() {
        List<BookingStatus> activeStatuses = List.of(
                BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED,
                BookingStatus.DISPATCHED, BookingStatus.IN_TRANSIT, BookingStatus.ARRIVED);

        long totalUsers = userRepository.count();
        long totalApartments = apartmentRepository.count();
        long approvedSuppliers = supplierRepository.findByApprovalStatus(ApprovalStatus.APPROVED).size();
        long pendingSuppliers = supplierRepository.findByApprovalStatus(ApprovalStatus.PENDING).size();
        long registeredTankers = tankerRepository.count();
        long activeBookings = bookingRepository.countByStatusIn(activeStatuses);
        long emergencyRequests = bookingRepository.countByPriorityAndStatusIn(BookingPriority.EMERGENCY, activeStatuses);
        long completedDeliveries = bookingRepository.countByStatusIn(List.of(BookingStatus.DELIVERED));
        BigDecimal totalPlatformTransactions = paymentRepository.findAll().stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "totalUsers", totalUsers,
                "totalApartments", totalApartments,
                "approvedSuppliers", approvedSuppliers,
                "pendingSuppliers", pendingSuppliers,
                "registeredTankers", registeredTankers,
                "activeBookings", activeBookings,
                "emergencyRequests", emergencyRequests,
                "completedDeliveries", completedDeliveries,
                "totalPlatformTransactions", totalPlatformTransactions
        );
    }

    @Transactional(readOnly = true)
    public Page<AuthResponse.UserProfileResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(authService::buildProfile);
    }

    @Transactional(readOnly = true)
    public List<SupplierDto> getAllSuppliers() {
        return supplierRepository.findAll().stream().map(supplierService::toSupplierDto).toList();
    }

    @Transactional
    public SupplierDto updateSupplierApproval(Long supplierId, ApprovalStatus status, String remarks) {
        TankerSupplier sup = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        sup.setApprovalStatus(status);
        sup.setAvailable(status == ApprovalStatus.APPROVED);
        sup = supplierRepository.save(sup);

        notificationService.createAndSend(sup.getUser().getId(), null,
                "Supplier Verification: " + status,
                "Your supplier account (" + sup.getBusinessName() + ") has been " + status + (remarks != null ? ": " + remarks : ""),
                "SUPPLIER_APPROVAL", status == ApprovalStatus.APPROVED ? "INFO" : "WARNING", null);

        var actor = securityUtils.getCurrentUser();
        auditService.log(actor.getId(), actor.getEmail(), "SUPPLIER_" + status, "TankerSupplier",
                sup.getId().toString(), sup.getBusinessName());

        return supplierService.toSupplierDto(sup);
    }

    @Transactional
    public AuthResponse.UserProfileResponse updateUserStatus(Long userId, boolean active) {
        User user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(active);
        user = userRepository.save(user);

        var actor = securityUtils.getCurrentUser();
        auditService.log(actor.getId(), actor.getEmail(), active ? "USER_ACTIVATED" : "USER_DEACTIVATED",
                "User", user.getId().toString(), user.getEmail());

        return authService.buildProfile(user);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public List<SystemSetting> getSettings() {
        return settingRepository.findAll();
    }

    @Transactional
    public List<SystemSetting> updateSettings(Map<String, String> updates) {
        updates.forEach((key, value) -> {
            SystemSetting setting = settingRepository.findById(key).orElseGet(() -> {
                SystemSetting s = new SystemSetting();
                s.setSettingKey(key);
                return s;
            });
            setting.setSettingValue(value);
            settingRepository.save(setting);
        });
        var actor = securityUtils.getCurrentUser();
        auditService.log(actor.getId(), actor.getEmail(), "SYSTEM_SETTINGS_UPDATED",
                "SystemSetting", "batch", "Updated keys: " + updates.keySet());
        return settingRepository.findAll();
    }
}
