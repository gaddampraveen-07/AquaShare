package com.aquashare.service;

import com.aquashare.dto.request.AuthRequests.*;
import com.aquashare.dto.request.LoginRequest;
import com.aquashare.dto.request.RegisterRequest;
import com.aquashare.dto.response.AuthResponse;
import com.aquashare.entity.*;
import com.aquashare.enums.ApprovalStatus;
import com.aquashare.enums.RoleName;
import com.aquashare.exception.*;
import com.aquashare.repository.*;
import com.aquashare.security.CustomUserDetails;
import com.aquashare.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final ApartmentInvitationRepository invitationRepository;
    private final ApartmentResidentRepository residentRepository;
    private final ApartmentRepository apartmentRepository;
    private final TankerSupplierRepository supplierRepository;
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;
    private final long accessExpirationMs;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       ApartmentInvitationRepository invitationRepository,
                       ApartmentResidentRepository residentRepository,
                       ApartmentRepository apartmentRepository,
                       TankerSupplierRepository supplierRepository,
                       DriverRepository driverRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       AuditService auditService,
                       @Value("${aquashare.jwt.access-expiration-ms}") long accessExpirationMs) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.invitationRepository = invitationRepository;
        this.residentRepository = residentRepository;
        this.apartmentRepository = apartmentRepository;
        this.supplierRepository = supplierRepository;
        this.driverRepository = driverRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditService = auditService;
        this.accessExpirationMs = accessExpirationMs;
    }

    public record AuthTokensResult(AuthResponse response, String rawRefreshToken) {}

    @Transactional
    public AuthTokensResult register(RegisterRequest req) {
        if (req.role() == RoleName.ADMIN) {
            throw new ForbiddenException("Public registration cannot create Administrator accounts");
        }
        if (req.role() == RoleName.DRIVER) {
            throw new ForbiddenException("Drivers must be registered and assigned by an approved Tanker Supplier");
        }
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByMobileNumber(req.mobileNumber())) {
            throw new ConflictException("An account with this mobile number already exists");
        }

        Role role = roleRepository.findByName(req.role())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.role()));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setMobileNumber(req.mobileNumber().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setActive(true);
        user.setEmailVerified(true);
        user.setRoles(Set.of(role));
        user = userRepository.save(user);

        if (req.role() == RoleName.RESIDENT) {
            registerResidentMembership(user, req);
        } else if (req.role() == RoleName.TANKER_SUPPLIER) {
            registerSupplierProfile(user, req);
        }

        auditService.log(user.getId(), user.getEmail(), "USER_REGISTERED", "User", user.getId().toString(),
                "Registered with role " + req.role());

        return issueTokensForUser(user);
    }

    private void registerResidentMembership(User user, RegisterRequest req) {
        if (!StringUtils.hasText(req.invitationCode())) {
            throw new BadRequestException("Apartment invitation code is required for Resident registration");
        }
        ApartmentInvitation invitation = invitationRepository.findByCodeIgnoreCase(req.invitationCode().trim())
                .orElseThrow(() -> new BadRequestException("Invalid apartment invitation code"));
        if (!invitation.isActive() || invitation.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Apartment invitation code has expired or is inactive");
        }
        if (invitation.getUsedCount() >= invitation.getMaxUses()) {
            throw new BadRequestException("Apartment invitation code has reached its maximum usage limit");
        }
        if (!StringUtils.hasText(req.flatNumber())) {
            throw new BadRequestException("Flat number is required for resident verification");
        }

        ApartmentResident resident = new ApartmentResident();
        resident.setApartment(invitation.getApartment());
        resident.setUser(user);
        resident.setBlockName(StringUtils.hasText(req.blockName()) ? req.blockName().trim() : "Main");
        resident.setFlatNumber(req.flatNumber().trim());
        resident.setFamilyMembers(req.familyMembers() != null && req.familyMembers() > 0 ? req.familyMembers() : 1);
        resident.setVerified(true);
        residentRepository.save(resident);

        invitation.setUsedCount(invitation.getUsedCount() + 1);
        invitationRepository.save(invitation);
    }

    private void registerSupplierProfile(User user, RegisterRequest req) {
        if (!StringUtils.hasText(req.businessName()) || !StringUtils.hasText(req.licenseNumber())
                || !StringUtils.hasText(req.address())) {
            throw new BadRequestException("Business name, license number, and address are required for Tanker Supplier registration");
        }
        if (supplierRepository.existsByLicenseNumber(req.licenseNumber().trim())) {
            throw new ConflictException("A supplier with this license number already exists");
        }
        TankerSupplier supplier = new TankerSupplier();
        supplier.setUser(user);
        supplier.setBusinessName(req.businessName().trim());
        supplier.setLicenseNumber(req.licenseNumber().trim());
        supplier.setGstNumber(req.gstNumber());
        supplier.setAddress(req.address().trim());
        supplier.setServiceAreas(StringUtils.hasText(req.serviceAreas()) ? req.serviceAreas().trim() : "Hyderabad");
        supplier.setLatitude(req.latitude() != null ? req.latitude() : new BigDecimal("17.4326000"));
        supplier.setLongitude(req.longitude() != null ? req.longitude() : new BigDecimal("78.4071000"));
        supplier.setBasePricePer1000l(req.basePricePer1000l() != null ? req.basePricePer1000l() : new BigDecimal("220.00"));
        supplier.setApprovalStatus(ApprovalStatus.PENDING);
        supplier.setAvailable(false);
        supplierRepository.save(supplier);
    }

    @Transactional
    public AuthTokensResult login(LoginRequest req) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password()));
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findWithRolesById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        auditService.log(user.getId(), user.getEmail(), "USER_LOGIN", "User", user.getId().toString(), "Login successful");
        return issueTokensForUser(user);
    }

    @Transactional
    public AuthTokensResult refresh(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new UnauthorizedException("Refresh token missing");
        }
        String hash = JwtTokenProvider.sha256(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }
        User user = userRepository.findWithRolesById(existing.getUser().getId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        if (!user.isActive()) {
            throw new ForbiddenException("Account is deactivated");
        }

        // Rotate refresh token
        existing.setRevoked(true);
        refreshTokenRepository.save(existing);
        return issueTokensForUser(user);
    }

    @Transactional
    public void logout(String rawRefreshToken, Long currentUserId) {
        if (StringUtils.hasText(rawRefreshToken)) {
            String hash = JwtTokenProvider.sha256(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
                rt.setRevoked(true);
                refreshTokenRepository.save(rt);
            });
        }
        if (currentUserId != null) {
            userRepository.findById(currentUserId).ifPresent(refreshTokenRepository::revokeAllByUser);
        }
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("No account found with this email"));

        String rawToken = generateSecureToken();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(JwtTokenProvider.sha256(rawToken));
        resetToken.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        resetToken.setUsed(false);
        passwordResetTokenRepository.save(resetToken);

        auditService.log(user.getId(), user.getEmail(), "PASSWORD_RESET_REQUESTED", "User", user.getId().toString(),
                "Password reset token issued");
        log.info("Password reset token generated for {} (dev reference only, never expose in production email logs)", user.getEmail());
        return rawToken;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        String hash = JwtTokenProvider.sha256(req.token().trim());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Password reset token has expired or already been used");
        }
        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        refreshTokenRepository.revokeAllByUser(user);

        auditService.log(user.getId(), user.getEmail(), "PASSWORD_RESET_COMPLETED", "User", user.getId().toString(),
                "Password reset successfully");
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUser(user);
        auditService.log(user.getId(), user.getEmail(), "PASSWORD_CHANGED", "User", user.getId().toString(),
                "Password changed by user");
    }

    @Transactional
    public AuthResponse.UserProfileResponse updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String cleanMobile = req.mobileNumber().trim();
        if (!user.getMobileNumber().equals(cleanMobile) && userRepository.existsByMobileNumber(cleanMobile)) {
            throw new ConflictException("Mobile number already in use");
        }
        user.setFullName(req.fullName().trim());
        user.setMobileNumber(cleanMobile);
        user = userRepository.save(user);
        return buildProfile(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildProfile(user);
    }

    private AuthTokensResult issueTokensForUser(User user) {
        CustomUserDetails details = new CustomUserDetails(user);
        String accessToken = jwtTokenProvider.generateAccessToken(details);
        String rawRefresh = generateSecureToken();

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(JwtTokenProvider.sha256(rawRefresh));
        rt.setExpiresAt(Instant.now().plusMillis(jwtTokenProvider.getRefreshExpirationMs()));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);

        AuthResponse response = new AuthResponse(accessToken, "Bearer", accessExpirationMs, buildProfile(user));
        return new AuthTokensResult(response, rawRefresh);
    }

    public AuthResponse.UserProfileResponse buildProfile(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        Long apartmentId = null;
        String apartmentName = null;
        Long supplierId = null;
        String supplierApprovalStatus = null;
        Long driverId = null;

        if (roles.contains(RoleName.APARTMENT_MANAGER.name())) {
            List<Apartment> managed = apartmentRepository.findByManagerId(user.getId());
            if (!managed.isEmpty()) {
                apartmentId = managed.get(0).getId();
                apartmentName = managed.get(0).getName();
            }
        } else if (roles.contains(RoleName.RESIDENT.name())) {
            var resOpt = residentRepository.findByUserId(user.getId());
            if (resOpt.isPresent()) {
                apartmentId = resOpt.get().getApartment().getId();
                apartmentName = resOpt.get().getApartment().getName();
            }
        } else if (roles.contains(RoleName.TANKER_SUPPLIER.name())) {
            var supOpt = supplierRepository.findByUserId(user.getId());
            if (supOpt.isPresent()) {
                supplierId = supOpt.get().getId();
                supplierApprovalStatus = supOpt.get().getApprovalStatus().name();
            }
        } else if (roles.contains(RoleName.DRIVER.name())) {
            var drvOpt = driverRepository.findByUserId(user.getId());
            if (drvOpt.isPresent()) {
                driverId = drvOpt.get().getId();
            }
        }

        return new AuthResponse.UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.isActive(),
                roles,
                apartmentId,
                apartmentName,
                supplierId,
                supplierApprovalStatus,
                driverId,
                user.getCreatedAt()
        );
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
