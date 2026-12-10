package com.aquashare.controller;

import com.aquashare.dto.response.ApartmentResponses.*;
import com.aquashare.dto.response.BookingResponses.BookingDto;
import com.aquashare.entity.ApartmentResident;
import com.aquashare.enums.BookingStatus;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.ApartmentResidentRepository;
import com.aquashare.repository.TankerBookingRepository;
import com.aquashare.security.SecurityUtils;
import com.aquashare.service.ApartmentService;
import com.aquashare.service.ComplaintService;
import com.aquashare.service.TankerBookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resident")
@PreAuthorize("hasRole('RESIDENT')")
public class ResidentController {

    private final ApartmentResidentRepository residentRepository;
    private final ApartmentService apartmentService;
    private final TankerBookingRepository bookingRepository;
    private final TankerBookingService bookingService;
    private final ComplaintService complaintService;
    private final SecurityUtils securityUtils;

    public ResidentController(ApartmentResidentRepository residentRepository,
                              ApartmentService apartmentService,
                              TankerBookingRepository bookingRepository,
                              TankerBookingService bookingService,
                              ComplaintService complaintService,
                              SecurityUtils securityUtils) {
        this.residentRepository = residentRepository;
        this.apartmentService = apartmentService;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.complaintService = complaintService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getResidentDashboard() {
        ApartmentResident resident = residentRepository.findByUserId(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));
        Long aptId = resident.getApartment().getId();

        ManagerDashboardDto aptSummary = apartmentService.getDashboard(aptId);
        List<BookingDto> upcomingDeliveries = bookingRepository
                .findByApartmentIdAndStatusInOrderByScheduledDeliveryTimeAsc(
                        aptId,
                        List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED,
                                BookingStatus.DISPATCHED, BookingStatus.IN_TRANSIT, BookingStatus.ARRIVED))
                .stream()
                .map(bookingService::toDto)
                .toList();

        List<ComplaintService.AnnouncementDto> announcements = complaintService.getAnnouncements(aptId);

        List<String> conservationTips = List.of(
                "Install low-flow aerators on kitchen and bathroom taps to cut usage by 30%.",
                "Run washing machines and dishwashers only on full loads.",
                "Report dripping taps, pipe leaks, or overflowing sumps immediately via Report Issue.",
                "Reuse RO reject water for floor cleaning and balcony plants."
        );

        return ResponseEntity.ok(Map.of(
                "apartmentId", aptId,
                "apartmentName", resident.getApartment().getName(),
                "flatNumber", resident.getFlatNumber(),
                "blockName", resident.getBlockName() != null ? resident.getBlockName() : "",
                "monthlyWaterChargePerFlat", resident.getApartment().getMonthlyWaterChargePerFlat(),
                "waterSummary", aptSummary,
                "upcomingDeliveries", upcomingDeliveries,
                "announcements", announcements,
                "conservationTips", conservationTips
        ));
    }
}
