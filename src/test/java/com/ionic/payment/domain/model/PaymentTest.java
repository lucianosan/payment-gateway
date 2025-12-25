package com.ionic.payment.domain.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void shouldCreatePaymentWithPendingStatus() {
        BigDecimal amount = new BigDecimal("100.00");
        Payment payment = new Payment(amount, "BRL", "Test Payment", "PAYPAL");

        assertNotNull(payment.getId());
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(amount, payment.getAmount());
        assertNotNull(payment.getCreatedAt());
        assertNotNull(payment.getUpdatedAt());
    }

    @Test
    void shouldApprovePayment() {
        Payment payment = new Payment(new BigDecimal("100.00"), "BRL", "Test", "PAYPAL");
        payment.approve();
        assertEquals(PaymentStatus.APPROVED, payment.getStatus());
    }

    @Test
    void shouldRejectPayment() {
        Payment payment = new Payment(new BigDecimal("100.00"), "BRL", "Test", "PAYPAL");
        payment.reject();
        assertEquals(PaymentStatus.REJECTED, payment.getStatus());
    }

    @Test
    void shouldFailPayment() {
        Payment payment = new Payment(new BigDecimal("100.00"), "BRL", "Test", "PAYPAL");
        payment.fail();
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
    }
}
