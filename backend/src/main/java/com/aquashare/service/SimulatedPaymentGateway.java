package com.aquashare.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class SimulatedPaymentGateway implements PaymentGateway {

    @Override
    public PaymentGatewayResult processPayment(Long apartmentId, Long bookingId, BigDecimal amount, String method) {
        String txnRef = "SIM-TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        return new PaymentGatewayResult(
                true,
                "SIMULATED",
                txnRef,
                true,
                "Simulated payment recorded (not a live bank/card charge)"
        );
    }
}
