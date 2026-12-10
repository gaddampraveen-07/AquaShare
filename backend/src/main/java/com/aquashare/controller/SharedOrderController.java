package com.aquashare.controller;

import com.aquashare.dto.request.SharedOrderRequests.*;
import com.aquashare.dto.response.SharedOrderResponses.SharedOrderDto;
import com.aquashare.service.SharedOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shared-orders")
public class SharedOrderController {

    private final SharedOrderService sharedOrderService;

    public SharedOrderController(SharedOrderService sharedOrderService) {
        this.sharedOrderService = sharedOrderService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<SharedOrderDto> create(@Valid @RequestBody CreateSharedOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sharedOrderService.createSharedOrder(request));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<SharedOrderDto>> getNearby(@RequestParam Long apartmentId) {
        return ResponseEntity.ok(sharedOrderService.getNearbySharedOrders(apartmentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SharedOrderDto> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(sharedOrderService.getSharedOrder(id));
    }

    @PostMapping("/{id}/join")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<SharedOrderDto> join(@PathVariable Long id,
                                               @Valid @RequestBody JoinSharedOrderRequest request) {
        return ResponseEntity.ok(sharedOrderService.joinSharedOrder(id, request));
    }

    @PostMapping("/{id}/leave")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<SharedOrderDto> leave(@PathVariable Long id,
                                                @RequestParam Long apartmentId) {
        return ResponseEntity.ok(sharedOrderService.leaveSharedOrder(id, apartmentId));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<SharedOrderDto> confirm(@PathVariable Long id,
                                                  @Valid @RequestBody ConfirmSharedOrderRequest request) {
        return ResponseEntity.ok(sharedOrderService.confirmSharedOrder(id, request));
    }
}
