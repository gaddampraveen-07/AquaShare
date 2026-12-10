package com.aquashare.controller;

import com.aquashare.dto.response.AuthResponse;
import com.aquashare.dto.response.BookingResponses.SupplierDto;
import com.aquashare.entity.AuditLog;
import com.aquashare.entity.SystemSetting;
import com.aquashare.enums.ApprovalStatus;
import com.aquashare.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/users")
    public ResponseEntity<Page<AuthResponse.UserProfileResponse>> getUsers(Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllUsers(pageable));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<AuthResponse.UserProfileResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(adminService.updateUserStatus(id, active));
    }

    @GetMapping("/suppliers")
    public ResponseEntity<List<SupplierDto>> getSuppliers() {
        return ResponseEntity.ok(adminService.getAllSuppliers());
    }

    @PatchMapping("/suppliers/{id}/approve")
    public ResponseEntity<SupplierDto> approveSupplier(@PathVariable Long id,
                                                       @RequestBody(required = false) Map<String, String> body) {
        String remarks = body != null ? body.get("remarks") : null;
        return ResponseEntity.ok(adminService.updateSupplierApproval(id, ApprovalStatus.APPROVED, remarks));
    }

    @PatchMapping("/suppliers/{id}/reject")
    public ResponseEntity<SupplierDto> rejectSupplier(@PathVariable Long id,
                                                      @RequestBody(required = false) Map<String, String> body) {
        String remarks = body != null ? body.get("remarks") : null;
        return ResponseEntity.ok(adminService.updateSupplierApproval(id, ApprovalStatus.REJECTED, remarks));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(Pageable pageable) {
        return ResponseEntity.ok(adminService.getAuditLogs(pageable));
    }

    @GetMapping("/settings")
    public ResponseEntity<List<SystemSetting>> getSettings() {
        return ResponseEntity.ok(adminService.getSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<List<SystemSetting>> updateSettings(@RequestBody Map<String, String> updates) {
        return ResponseEntity.ok(adminService.updateSettings(updates));
    }
}
