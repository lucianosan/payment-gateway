package com.ionic.payment.domain.ports.out;

import com.ionic.payment.domain.model.Payment;

public interface PaymentGatewayIntegrationPort {
    void processPayment(Payment payment);
}
