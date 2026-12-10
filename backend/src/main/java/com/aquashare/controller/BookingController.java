package com.aquashare.controller;

import com.aquashare.algorithm.TankerAllocationService;
import com.aquashare.dto.request.BookingRequests.*;
import com.aquashare.dto.response.BookingResponses.*;
import com.aquashare.enums.BookingPriority;
import com.aquashare.service.TankerBookingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final TankerAllocationService allocationService;
    private final TankerBookingService bookingService;

    public BookingController(TankerAllocationService allocationService,
                             TankerBookingService bookingService) {
        this.allocationService = allocationService;
        this.bookingService = bookingService;
    }

    @GetMapping("/tankers/recommendations")
    public ResponseEntity<List<TankerRecommendationDto>> getRecommendations(
            @RequestParam Long apartmentId,
            @RequestParam(defaultValue = "5000") int requiredLitres,
            @RequestParam(required = false) Instant scheduledTime,
            @RequestParam(defaultValue = "false") boolean emergency) {
        return ResponseEntity.ok(allocationService.recommendTankers(apartmentId, requiredLitres, scheduledTime, emergency));
    }

    @PostMapping("/bookings")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request, BookingPriority.NORMAL));
    }

    @PostMapping("/bookings/emergency")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<BookingDto> createEmergencyBooking(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request, BookingPriority.EMERGENCY));
    }

    @GetMapping("/bookings")
    public ResponseEntity<Page<BookingDto>> getBookings(@RequestParam(required = false) Long apartmentId,
                                                        Pageable pageable) {
        return ResponseEntity.ok(bookingService.getBookings(apartmentId, pageable));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<BookingDto> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }

    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<BookingDto> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(bookingService.updateStatus(id, request));
    }

    @PatchMapping("/bookings/{id}/cancel")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<BookingDto> cancelBooking(@PathVariable Long id,
                                                    @Valid @RequestBody CancelBookingRequest request) {
        return ResponseEntity.ok(bookingService.cancelBooking(id, request));
    }

    @PatchMapping("/bookings/{id}/assign-driver")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<BookingDto> assignDriver(@PathVariable Long id,
                                                   @Valid @RequestBody AssignDriverRequest request) {
        return ResponseEntity.ok(bookingService.assignDriver(id, request));
    }

    @PostMapping("/feedback")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> submitFeedback(@Valid @RequestBody SubmitFeedbackRequest request) {
        bookingService.submitFeedback(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Feedback submitted"));
    }
}
