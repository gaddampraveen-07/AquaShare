package com.aquashare.service;

import com.aquashare.dto.request.BookingRequests.*;
import com.aquashare.dto.response.BookingResponses.*;
import com.aquashare.entity.*;
import com.aquashare.enums.ApprovalStatus;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import com.aquashare.enums.RoleName;
import com.aquashare.exception.*;
import com.aquashare.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
public class SupplierService {

    private final TankerSupplierRepository supplierRepository;
    private final TankerRepository tankerRepository;
    private final DriverRepository driverRepository;
    private final TankerBookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessControlService accessControlService;

    public SupplierService(TankerSupplierRepository supplierRepository,
                           TankerRepository tankerRepository,
                           DriverRepository driverRepository,
                           TankerBookingRepository bookingRepository,
                           UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           AccessControlService accessControlService) {
        this.supplierRepository = supplierRepository;
        this.tankerRepository = tankerRepository;
        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessControlService = accessControlService;
    }

    @Transactional(readOnly = true)
    public List<SupplierDto> getAvailableSuppliers() {
        return supplierRepository.findByApprovalStatusAndAvailableTrue(ApprovalStatus.APPROVED)
                .stream()
                .map(this::toSupplierDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupplierDashboardDto getDashboard() {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        List<Tanker> tankers = tankerRepository.findBySupplierId(sup.getId());
        long totalTankers = tankers.size();
        long availableTankers = tankers.stream()
                .filter(t -> !t.isUnderMaintenance() && "AVAILABLE".equalsIgnoreCase(t.getStatus())).count();

        List<TankerBooking> all = bookingRepository
                .findBySupplierIdOrderByPriorityScoreDescCreatedAtDesc(sup.getId(), org.springframework.data.domain.Pageable.unpaged())
                .getContent();

        long active = all.stream().filter(b -> List.of(
                BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED, BookingStatus.DISPATCHED,
                BookingStatus.IN_TRANSIT, BookingStatus.ARRIVED).contains(b.getStatus())).count();
        long pending = all.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long completed = all.stream().filter(b -> b.getStatus() == BookingStatus.DELIVERED).count();
        long cancelled = all.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED || b.getStatus() == BookingStatus.REJECTED).count();
        long emergencies = all.stream().filter(b -> b.getPriority() == BookingPriority.EMERGENCY
                && b.getStatus() != BookingStatus.DELIVERED && b.getStatus() != BookingStatus.CANCELLED).count();
        BigDecimal revenue = all.stream()
                .filter(b -> b.getStatus() == BookingStatus.DELIVERED)
                .map(TankerBooking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SupplierDashboardDto(
                toSupplierDto(sup), totalTankers, availableTankers, active, pending,
                completed, cancelled, emergencies, revenue, sup.getRating());
    }

    @Transactional
    public TankerDto addTanker(CreateTankerRequest req) {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        if (tankerRepository.existsByRegistrationNumber(req.registrationNumber().trim().toUpperCase())) {
            throw new ConflictException("Tanker registration number already exists");
        }
        Tanker tanker = new Tanker();
        tanker.setSupplier(sup);
        tanker.setRegistrationNumber(req.registrationNumber().trim().toUpperCase());
        tanker.setCapacityLitres(req.capacityLitres());
        tanker.setPricePerTrip(req.pricePerTrip());
        tanker.setStatus("AVAILABLE");
        tanker.setUnderMaintenance(false);
        return toTankerDto(tankerRepository.save(tanker));
    }

    @Transactional
    public TankerDto updateTanker(Long tankerId, UpdateTankerRequest req) {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        Tanker tanker = tankerRepository.findById(tankerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tanker not found"));
        if (!tanker.getSupplier().getId().equals(sup.getId())) {
            throw new ForbiddenException("Cannot modify another supplier's tanker");
        }
        tanker.setCapacityLitres(req.capacityLitres());
        tanker.setPricePerTrip(req.pricePerTrip());
        tanker.setUnderMaintenance(req.underMaintenance());
        tanker.setStatus(req.underMaintenance() ? "MAINTENANCE" : req.status().trim().toUpperCase());
        return toTankerDto(tankerRepository.save(tanker));
    }

    @Transactional(readOnly = true)
    public List<TankerDto> getMyTankers() {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        return tankerRepository.findBySupplierId(sup.getId()).stream().map(this::toTankerDto).toList();
    }

    @Transactional
    public DriverDto createDriver(CreateDriverRequest req) {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        if (sup.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Supplier must be approved before registering drivers");
        }
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("Email already registered");
        }
        if (userRepository.existsByMobileNumber(req.mobileNumber())) {
            throw new ConflictException("Mobile number already registered");
        }
        if (driverRepository.existsByLicenseNumber(req.licenseNumber().trim())) {
            throw new ConflictException("Driver license number already registered");
        }

        Role driverRole = roleRepository.findByName(RoleName.DRIVER)
                .orElseThrow(() -> new ResourceNotFoundException("DRIVER role missing"));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setMobileNumber(req.mobileNumber().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setActive(true);
        user.setEmailVerified(true);
        user.setRoles(Set.of(driverRole));
        user = userRepository.save(user);

        Tanker assignedVehicle = null;
        if (req.vehicleAssignedId() != null) {
            assignedVehicle = tankerRepository.findById(req.vehicleAssignedId())
                    .orElseThrow(() -> new ResourceNotFoundException("Tanker not found"));
            if (!assignedVehicle.getSupplier().getId().equals(sup.getId())) {
                throw new ForbiddenException("Cannot assign another supplier's tanker");
            }
        }

        Driver driver = new Driver();
        driver.setSupplier(sup);
        driver.setUser(user);
        driver.setLicenseNumber(req.licenseNumber().trim());
        driver.setVehicleAssigned(assignedVehicle);
        driver.setAvailable(true);
        driver.setCurrentLatitude(sup.getLatitude());
        driver.setCurrentLongitude(sup.getLongitude());
        driver.setLocationSource("SIMULATED");
        driver = driverRepository.save(driver);

        return toDriverDto(driver);
    }

    @Transactional(readOnly = true)
    public List<DriverDto> getMyDrivers() {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        return driverRepository.findBySupplierId(sup.getId()).stream().map(this::toDriverDto).toList();
    }

    public SupplierDto toSupplierDto(TankerSupplier s) {
        List<TankerDto> tankers = tankerRepository.findBySupplierId(s.getId()).stream()
                .map(this::toTankerDto)
                .toList();
        return new SupplierDto(
                s.getId(), s.getBusinessName(), s.getLicenseNumber(), s.getGstNumber(),
                s.getAddress(), s.getServiceAreas(), s.getLatitude(), s.getLongitude(),
                s.getBasePricePer1000l(), s.getEmergencySurchargePct(), s.getAvgDeliveryMinutes(),
                s.getRating(), s.getTotalRatings(), s.getApprovalStatus(), s.isAvailable(), tankers);
    }

    public TankerDto toTankerDto(Tanker t) {
        return new TankerDto(t.getId(), t.getSupplier().getId(), t.getRegistrationNumber(),
                t.getCapacityLitres(), t.getPricePerTrip(), t.getStatus(), t.isUnderMaintenance());
    }

    public DriverDto toDriverDto(Driver d) {
        return new DriverDto(
                d.getId(), d.getUser().getId(), d.getSupplier().getId(),
                d.getUser().getFullName(), d.getUser().getEmail(), d.getUser().getMobileNumber(),
                d.getLicenseNumber(),
                d.getVehicleAssigned() != null ? d.getVehicleAssigned().getId() : null,
                d.getVehicleAssigned() != null ? d.getVehicleAssigned().getRegistrationNumber() : null,
                d.isAvailable(), d.getCurrentLatitude(), d.getCurrentLongitude(),
                d.getLocationSource(), d.getLastLocationAt());
    }
}
