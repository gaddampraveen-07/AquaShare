package com.aquashare.service;

import com.aquashare.entity.*;
import com.aquashare.enums.ComplaintStatus;
import com.aquashare.enums.RoleName;
import com.aquashare.exception.ForbiddenException;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ComplaintService {

    public record CreateComplaintRequest(
            @NotNull Long apartmentId,
            @NotBlank String category,
            @NotBlank String title,
            @NotBlank String description
    ) {}

    public record UpdateComplaintStatusRequest(
            @NotNull ComplaintStatus status,
            String resolutionNotes
    ) {}

    public record ComplaintDto(
            Long id,
            Long apartmentId,
            String apartmentName,
            Long submittedById,
            String submittedByName,
            String category,
            String title,
            String description,
            ComplaintStatus status,
            String resolutionNotes,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record AnnouncementDto(
            Long id,
            Long apartmentId,
            String apartmentName,
            String authorName,
            String title,
            String content,
            String targetRole,
            Instant createdAt
    ) {}

    public record CreateAnnouncementRequest(
            Long apartmentId,
            @NotBlank String title,
            @NotBlank String content,
            String targetRole
    ) {}

    private final ComplaintRepository complaintRepository;
    private final AnnouncementRepository announcementRepository;
    private final ApartmentRepository apartmentRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    public ComplaintService(ComplaintRepository complaintRepository,
                            AnnouncementRepository announcementRepository,
                            ApartmentRepository apartmentRepository,
                            UserRepository userRepository,
                            AccessControlService accessControlService,
                            NotificationService notificationService,
                            SecurityUtils securityUtils) {
        this.complaintRepository = complaintRepository;
        this.announcementRepository = announcementRepository;
        this.apartmentRepository = apartmentRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.notificationService = notificationService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public ComplaintDto createComplaint(CreateComplaintRequest req) {
        Apartment apt = accessControlService.requireApartmentMemberOrAdmin(req.apartmentId());
        User user = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Complaint c = new Complaint();
        c.setApartment(apt);
        c.setSubmittedBy(user);
        c.setCategory(req.category().trim().toUpperCase());
        c.setTitle(req.title().trim());
        c.setDescription(req.description().trim());
        c.setStatus(ComplaintStatus.OPEN);
        c = complaintRepository.save(c);

        notificationService.createAndSend(apt.getManager().getId(), apt,
                "New Resident Issue: " + c.getTitle(),
                user.getFullName() + " reported " + c.getCategory() + " issue.",
                "COMPLAINT_CREATED", "WARNING", null);

        return toDto(c);
    }

    @Transactional(readOnly = true)
    public Page<ComplaintDto> getComplaints(Long apartmentId, Pageable pageable) {
        if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            return complaintRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toDto);
        }
        if (securityUtils.hasRole(RoleName.RESIDENT.name())) {
            return complaintRepository.findBySubmittedByIdOrderByCreatedAtDesc(securityUtils.getCurrentUserId(), pageable)
                    .map(this::toDto);
        }
        if (apartmentId != null) {
            accessControlService.requireApartmentManagerOrAdmin(apartmentId);
            return complaintRepository.findByApartmentIdOrderByCreatedAtDesc(apartmentId, pageable).map(this::toDto);
        }
        List<Apartment> managed = apartmentRepository.findByManagerId(securityUtils.getCurrentUserId());
        if (managed.isEmpty()) {
            return Page.empty(pageable);
        }
        return complaintRepository.findByApartmentIdOrderByCreatedAtDesc(managed.get(0).getId(), pageable)
                .map(this::toDto);
    }

    @Transactional
    public ComplaintDto updateStatus(Long id, UpdateComplaintStatusRequest req) {
        Complaint c = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        if (!securityUtils.hasRole(RoleName.ADMIN.name()) && !securityUtils.hasRole(RoleName.APARTMENT_MANAGER.name())) {
            throw new ForbiddenException("Residents cannot resolve or modify complaint status");
        }
        if (!securityUtils.hasRole(RoleName.ADMIN.name())) {
            accessControlService.requireApartmentManagerOrAdmin(c.getApartment().getId());
        }

        User resolver = userRepository.findById(securityUtils.getCurrentUserId()).orElse(null);
        c.setStatus(req.status());
        c.setResolutionNotes(req.resolutionNotes());
        c.setResolvedBy(resolver);
        c = complaintRepository.save(c);

        notificationService.createAndSend(c.getSubmittedBy().getId(), c.getApartment(),
                "Complaint Updated: " + c.getTitle(),
                "Status changed to " + c.getStatus() + (req.resolutionNotes() != null ? " — " + req.resolutionNotes() : ""),
                "COMPLAINT_STATUS", "INFO", null);

        return toDto(c);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> getAnnouncements(Long apartmentId) {
        List<Announcement> list = apartmentId != null
                ? announcementRepository.findActiveForApartment(apartmentId)
                : announcementRepository.findByActiveTrueOrderByCreatedAtDesc();
        return list.stream().map(a -> new AnnouncementDto(
                a.getId(),
                a.getApartment() != null ? a.getApartment().getId() : null,
                a.getApartment() != null ? a.getApartment().getName() : "All Communities",
                a.getCreatedBy().getFullName(),
                a.getTitle(),
                a.getContent(),
                a.getTargetRole(),
                a.getCreatedAt()
        )).toList();
    }

    @Transactional
    public AnnouncementDto createAnnouncement(CreateAnnouncementRequest req) {
        User author = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Apartment apt = null;
        if (req.apartmentId() != null) {
            apt = accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());
        } else if (!securityUtils.hasRole(RoleName.ADMIN.name())) {
            throw new ForbiddenException("Only administrators can publish global announcements");
        }

        Announcement a = new Announcement();
        a.setApartment(apt);
        a.setCreatedBy(author);
        a.setTitle(req.title().trim());
        a.setContent(req.content().trim());
        a.setTargetRole(req.targetRole() != null ? req.targetRole() : "ALL");
        a.setActive(true);
        a = announcementRepository.save(a);

        return new AnnouncementDto(
                a.getId(),
                a.getApartment() != null ? a.getApartment().getId() : null,
                a.getApartment() != null ? a.getApartment().getName() : "All Communities",
                author.getFullName(),
                a.getTitle(),
                a.getContent(),
                a.getTargetRole(),
                a.getCreatedAt());
    }

    private ComplaintDto toDto(Complaint c) {
        return new ComplaintDto(
                c.getId(),
                c.getApartment().getId(),
                c.getApartment().getName(),
                c.getSubmittedBy().getId(),
                c.getSubmittedBy().getFullName(),
                c.getCategory(),
                c.getTitle(),
                c.getDescription(),
                c.getStatus(),
                c.getResolutionNotes(),
                c.getCreatedAt(),
                c.getUpdatedAt());
    }
}
