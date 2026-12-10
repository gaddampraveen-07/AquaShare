package com.aquashare.service;

import com.aquashare.dto.request.ApartmentRequests.*;
import com.aquashare.dto.response.ApartmentResponses.*;
import com.aquashare.entity.*;
import com.aquashare.enums.BookingStatus;
import com.aquashare.enums.RiskLevel;
import com.aquashare.enums.RoleName;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ApartmentService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final ApartmentRepository apartmentRepository;
    private final ApartmentBlockRepository blockRepository;
    private final ApartmentResidentRepository residentRepository;
    private final ApartmentInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final WaterTankRepository waterTankRepository;
    private final WaterConsumptionRecordRepository consumptionRepository;
    private final TankerBookingRepository bookingRepository;
    private final ExpenseRepository expenseRepository;
    private final WaterPredictionService predictionService;
    private final AccessControlService accessControlService;
    private final SecurityUtils securityUtils;

    public ApartmentService(ApartmentRepository apartmentRepository,
                            ApartmentBlockRepository blockRepository,
                            ApartmentResidentRepository residentRepository,
                            ApartmentInvitationRepository invitationRepository,
                            UserRepository userRepository,
                            WaterTankRepository waterTankRepository,
                            WaterConsumptionRecordRepository consumptionRepository,
                            TankerBookingRepository bookingRepository,
                            ExpenseRepository expenseRepository,
                            WaterPredictionService predictionService,
                            AccessControlService accessControlService,
                            SecurityUtils securityUtils) {
        this.apartmentRepository = apartmentRepository;
        this.blockRepository = blockRepository;
        this.residentRepository = residentRepository;
        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.waterTankRepository = waterTankRepository;
        this.consumptionRepository = consumptionRepository;
        this.bookingRepository = bookingRepository;
        this.expenseRepository = expenseRepository;
        this.predictionService = predictionService;
        this.accessControlService = accessControlService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public ApartmentDto createApartment(CreateApartmentRequest req) {
        User manager = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Manager user not found"));

        Apartment apt = new Apartment();
        applyApartmentFields(apt, req);
        apt.setManager(manager);
        apt = apartmentRepository.save(apt);

        if (req.blocks() != null) {
            for (BlockInput b : req.blocks()) {
                ApartmentBlock block = new ApartmentBlock();
                block.setApartment(apt);
                block.setBlockName(b.blockName().trim());
                block.setTotalFloors(b.totalFloors());
                block.setTotalFlats(b.totalFlats());
                blockRepository.save(block);
            }
        }
        return toDto(apt);
    }

    @Transactional
    public ApartmentDto updateApartment(Long apartmentId, CreateApartmentRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        applyApartmentFields(apt, req);
        return toDto(apartmentRepository.save(apt));
    }

    private void applyApartmentFields(Apartment apt, CreateApartmentRequest req) {
        apt.setName(req.name().trim());
        apt.setAddress(req.address().trim());
        apt.setCity(req.city().trim());
        apt.setPincode(req.pincode().trim());
        apt.setLatitude(req.latitude());
        apt.setLongitude(req.longitude());
        apt.setTotalBlocks(req.totalBlocks());
        apt.setTotalFlats(req.totalFlats());
        apt.setResidentCount(req.residentCount());
        apt.setMonthlyWaterChargePerFlat(
                req.monthlyWaterChargePerFlat() != null ? req.monthlyWaterChargePerFlat() : BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public ApartmentDto getApartment(Long apartmentId) {
        Apartment apt = accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        return toDto(apt);
    }

    @Transactional(readOnly = true)
    public List<ApartmentDto> getMyApartments() {
        Long userId = securityUtils.getCurrentUserId();
        if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            return apartmentRepository.findAll().stream().map(this::toDto).toList();
        }
        if (securityUtils.hasRole(RoleName.RESIDENT.name())) {
            return residentRepository.findByUserId(userId)
                    .map(r -> List.of(toDto(r.getApartment())))
                    .orElse(List.of());
        }
        return apartmentRepository.findByManagerId(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ResidentDto> getResidents(Long apartmentId) {
        accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        return residentRepository.findByApartmentId(apartmentId).stream()
                .map(r -> new ResidentDto(
                        r.getId(),
                        r.getUser().getId(),
                        r.getUser().getFullName(),
                        r.getUser().getEmail(),
                        r.getUser().getMobileNumber(),
                        r.getBlockName(),
                        r.getFlatNumber(),
                        r.getFamilyMembers(),
                        r.isVerified(),
                        r.getJoinedAt()))
                .toList();
    }

    @Transactional
    public InvitationDto createInvitation(Long apartmentId, CreateInvitationRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        User creator = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int maxUses = req.maxUses() != null ? req.maxUses() : 50;
        int validDays = req.validDays() != null ? req.validDays() : 30;

        ApartmentInvitation inv = new ApartmentInvitation();
        inv.setApartment(apt);
        inv.setCode(generateInvitationCode(apt.getName()));
        inv.setMaxUses(maxUses);
        inv.setUsedCount(0);
        inv.setActive(true);
        inv.setExpiresAt(Instant.now().plus(validDays, ChronoUnit.DAYS));
        inv.setCreatedBy(creator);
        inv = invitationRepository.save(inv);

        return toInvitationDto(inv);
    }

    @Transactional(readOnly = true)
    public List<InvitationDto> getInvitations(Long apartmentId) {
        accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        return invitationRepository.findByApartmentIdOrderByCreatedAtDesc(apartmentId).stream()
                .map(this::toInvitationDto)
                .toList();
    }

    @Transactional
    public ManagerDashboardDto getDashboard(Long apartmentId) {
        Apartment apt = accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        List<WaterTank> tanks = waterTankRepository.findByApartmentId(apartmentId);

        BigDecimal currentWater = tanks.stream()
                .map(WaterTank::getCurrentLevelLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCap = tanks.stream()
                .map(WaterTank::getCapacityLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double fillPct = totalCap.compareTo(BigDecimal.ZERO) > 0
                ? currentWater.multiply(BigDecimal.valueOf(100))
                .divide(totalCap, 2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;

        ZoneId ist = ZoneId.of("Asia/Kolkata");
        Instant startOfDay = LocalDate.now(ist).atStartOfDay(ist).toInstant();
        Instant startOfMonth = LocalDate.now(ist).withDayOfMonth(1).atStartOfDay(ist).toInstant();
        Instant now = Instant.now();

        BigDecimal consumedToday = consumptionRepository
                .findByApartmentIdAndPeriodEndBetweenOrderByPeriodEndAsc(apartmentId, startOfDay, now).stream()
                .map(WaterConsumptionRecord::getConsumedLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal monthlyExpense = expenseRepository
                .findByApartmentIdAndExpenseDateBetweenOrderByExpenseDateAsc(apartmentId, startOfMonth, now).stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeBookings = bookingRepository.findByApartmentIdAndStatusInOrderByScheduledDeliveryTimeAsc(
                apartmentId,
                List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED,
                        BookingStatus.DISPATCHED, BookingStatus.IN_TRANSIT, BookingStatus.ARRIVED)).size();

        long registeredResidents = residentRepository.findByApartmentId(apartmentId).size();

        PredictionDto prediction = predictionService.calculateAndSavePrediction(apartmentId, false);

        List<WaterTankDto> tankDtos = tanks.stream().map(WaterTankService::toTankDto).toList();

        return new ManagerDashboardDto(
                toDto(apt),
                currentWater,
                totalCap,
                fillPct,
                consumedToday,
                prediction.avgHourlyConsumption(),
                prediction.estimatedHoursRemaining(),
                prediction.riskLevel(),
                activeBookings,
                monthlyExpense,
                registeredResidents,
                prediction,
                tankDtos
        );
    }

    public ApartmentDto toDto(Apartment apt) {
        List<BlockDto> blocks = blockRepository.findByApartmentId(apt.getId()).stream()
                .map(b -> new BlockDto(b.getId(), b.getBlockName(), b.getTotalFloors(), b.getTotalFlats()))
                .toList();
        return new ApartmentDto(
                apt.getId(),
                apt.getName(),
                apt.getAddress(),
                apt.getCity(),
                apt.getPincode(),
                apt.getLatitude(),
                apt.getLongitude(),
                apt.getTotalBlocks(),
                apt.getTotalFlats(),
                apt.getResidentCount(),
                apt.getMonthlyWaterChargePerFlat(),
                apt.getManager().getId(),
                apt.getManager().getFullName(),
                blocks,
                apt.getCreatedAt()
        );
    }

    private InvitationDto toInvitationDto(ApartmentInvitation inv) {
        return new InvitationDto(
                inv.getId(), inv.getCode(), inv.getMaxUses(), inv.getUsedCount(),
                inv.isActive(), inv.getExpiresAt(), inv.getCreatedAt());
    }

    private String generateInvitationCode(String apartmentName) {
        String prefix = apartmentName.replaceAll("[^A-Za-z]", "").toUpperCase();
        prefix = prefix.length() >= 4 ? prefix.substring(0, 4) : (prefix + "AQUA").substring(0, 4);
        StringBuilder sb = new StringBuilder(prefix).append("-");
        for (int i = 0; i < 6; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
