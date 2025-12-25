package com.ionic.payment.domain.ports.out;

import com.ionic.payment.domain.model.Payment;

public interface PaymentEventPublisherPort {
    void publishPaymentCreated(Payment payment);
    void publishPaymentStatusChanged(Payment payment);
}
