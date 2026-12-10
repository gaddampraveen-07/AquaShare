package com.aquashare.controller;

import com.aquashare.dto.request.BookingRequests.*;
import com.aquashare.dto.response.BookingResponses.*;
import com.aquashare.service.SupplierService;
import com.aquashare.service.TankerBookingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SupplierController {

    private final SupplierService supplierService;
    private final TankerBookingService bookingService;

    public SupplierController(SupplierService supplierService, TankerBookingService bookingService) {
        this.supplierService = supplierService;
        this.bookingService = bookingService;
    }

    @GetMapping("/suppliers/available")
    public ResponseEntity<List<SupplierDto>> getAvailableSuppliers() {
        return ResponseEntity.ok(supplierService.getAvailableSuppliers());
    }

    @GetMapping("/supplier/dashboard")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<SupplierDashboardDto> getDashboard() {
        return ResponseEntity.ok(supplierService.getDashboard());
    }

    @GetMapping("/supplier/tankers")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<List<TankerDto>> getMyTankers() {
        return ResponseEntity.ok(supplierService.getMyTankers());
    }

    @PostMapping("/supplier/tankers")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<TankerDto> addTanker(@Valid @RequestBody CreateTankerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.addTanker(request));
    }

    @PutMapping("/supplier/tankers/{id}")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<TankerDto> updateTanker(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateTankerRequest request) {
        return ResponseEntity.ok(supplierService.updateTanker(id, request));
    }

    @GetMapping("/supplier/drivers")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<List<DriverDto>> getMyDrivers() {
        return ResponseEntity.ok(supplierService.getMyDrivers());
    }

    @PostMapping("/supplier/drivers")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<DriverDto> createDriver(@Valid @RequestBody CreateDriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.createDriver(request));
    }

    @GetMapping("/supplier/bookings")
    @PreAuthorize("hasRole('TANKER_SUPPLIER')")
    public ResponseEntity<Page<BookingDto>> getSupplierBookings(Pageable pageable) {
        return ResponseEntity.ok(bookingService.getBookings(null, pageable));
    }
}
