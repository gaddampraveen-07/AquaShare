package com.aquashare.controller;

import com.aquashare.dto.request.BookingRequests.VerifyOtpRequest;
import com.aquashare.dto.response.BookingResponses.DeliveryVerificationResultDto;
import com.aquashare.dto.response.BookingResponses.OtpGenerationDto;
import com.aquashare.service.DeliveryVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryVerificationService verificationService;

    public DeliveryController(DeliveryVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping("/{id}/generate-otp")
    public ResponseEntity<OtpGenerationDto> generateOtp(@PathVariable Long id) {
        return ResponseEntity.ok(verificationService.generateOtp(id));
    }

    @PostMapping("/{id}/verify-otp")
    public ResponseEntity<DeliveryVerificationResultDto> verifyOtp(@PathVariable Long id,
                                                                   @Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(verificationService.verifyOtp(id, request));
    }
}
