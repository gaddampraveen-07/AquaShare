package com.aquashare.service;

import com.aquashare.entity.Payment;
import java.math.BigDecimal;

/**
 * Payment gateway abstraction supporting simulated payments now and Razorpay integration in the future.
 */
public interface PaymentGateway {
    PaymentGatewayResult processPayment(Long apartmentId, Long bookingId, BigDecimal amount, String method);

    record PaymentGatewayResult(
            boolean success,
            String provider,
            String transactionReference,
            boolean simulated,
            String message
    ) {}
}
