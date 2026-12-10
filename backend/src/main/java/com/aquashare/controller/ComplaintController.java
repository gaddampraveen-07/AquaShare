package com.aquashare.controller;

import com.aquashare.service.ComplaintService;
import com.aquashare.service.ComplaintService.*;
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
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/complaints")
    public ResponseEntity<ComplaintDto> createComplaint(@Valid @RequestBody CreateComplaintRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.createComplaint(request));
    }

    @GetMapping("/complaints")
    public ResponseEntity<Page<ComplaintDto>> getComplaints(@RequestParam(required = false) Long apartmentId,
                                                            Pageable pageable) {
        return ResponseEntity.ok(complaintService.getComplaints(apartmentId, pageable));
    }

    @PatchMapping("/complaints/{id}/status")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ComplaintDto> updateStatus(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateComplaintStatusRequest request) {
        return ResponseEntity.ok(complaintService.updateStatus(id, request));
    }

    @GetMapping("/announcements")
    public ResponseEntity<List<AnnouncementDto>> getAnnouncements(@RequestParam(required = false) Long apartmentId) {
        return ResponseEntity.ok(complaintService.getAnnouncements(apartmentId));
    }

    @PostMapping("/announcements")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<AnnouncementDto> createAnnouncement(@Valid @RequestBody CreateAnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.createAnnouncement(request));
    }
}
