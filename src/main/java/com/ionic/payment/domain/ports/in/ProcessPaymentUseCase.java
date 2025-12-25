package com.ionic.payment.domain.ports.in;

import com.ionic.payment.domain.model.Payment;
import java.math.BigDecimal;
import java.util.UUID;

public interface ProcessPaymentUseCase {
    Payment processPayment(BigDecimal amount, String currency, String description, String method);
    Payment getPaymentById(UUID id);
}
