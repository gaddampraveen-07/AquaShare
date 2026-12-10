package com.aquashare.controller;

import com.aquashare.dto.request.BookingRequests.*;
import com.aquashare.dto.response.BookingResponses.*;
import com.aquashare.service.DriverService;
import com.aquashare.service.TankerBookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver")
@PreAuthorize("hasRole('DRIVER')")
public class DriverController {

    private final DriverService driverService;
    private final TankerBookingService bookingService;

    public DriverController(DriverService driverService, TankerBookingService bookingService) {
        this.driverService = driverService;
        this.bookingService = bookingService;
    }

    @GetMapping("/profile")
    public ResponseEntity<DriverDto> getProfile() {
        return ResponseEntity.ok(driverService.getMyProfile());
    }

    @GetMapping("/deliveries")
    public ResponseEntity<List<BookingDto>> getDeliveries() {
        return ResponseEntity.ok(driverService.getAssignedDeliveries());
    }

    @PatchMapping("/deliveries/{id}/status")
    public ResponseEntity<BookingDto> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(bookingService.updateStatus(id, request));
    }

    @PostMapping("/deliveries/{id}/location")
    public ResponseEntity<DriverDto> updateLocation(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateDriverLocationRequest request) {
        return ResponseEntity.ok(driverService.updateLocation(id, request));
    }
}
