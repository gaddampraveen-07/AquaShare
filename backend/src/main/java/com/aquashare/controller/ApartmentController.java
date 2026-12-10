package com.aquashare.controller;

import com.aquashare.dto.request.ApartmentRequests.*;
import com.aquashare.dto.response.ApartmentResponses.*;
import com.aquashare.service.ApartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/apartments")
public class ApartmentController {

    private final ApartmentService apartmentService;

    public ApartmentController(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ApartmentDto> createApartment(@Valid @RequestBody CreateApartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(apartmentService.createApartment(request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ApartmentDto>> getMyApartments() {
        return ResponseEntity.ok(apartmentService.getMyApartments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApartmentDto> getApartment(@PathVariable Long id) {
        return ResponseEntity.ok(apartmentService.getApartment(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ApartmentDto> updateApartment(@PathVariable Long id,
                                                        @Valid @RequestBody CreateApartmentRequest request) {
        return ResponseEntity.ok(apartmentService.updateApartment(id, request));
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<ManagerDashboardDto> getDashboard(@PathVariable Long id) {
        return ResponseEntity.ok(apartmentService.getDashboard(id));
    }

    @GetMapping("/{id}/residents")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<List<ResidentDto>> getResidents(@PathVariable Long id) {
        return ResponseEntity.ok(apartmentService.getResidents(id));
    }

    @PostMapping("/{id}/invitations")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<InvitationDto> createInvitation(@PathVariable Long id,
                                                          @RequestBody(required = false) CreateInvitationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apartmentService.createInvitation(id, request != null ? request : new CreateInvitationRequest(50, 30)));
    }

    @GetMapping("/{id}/invitations")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<List<InvitationDto>> getInvitations(@PathVariable Long id) {
        return ResponseEntity.ok(apartmentService.getInvitations(id));
    }
}
