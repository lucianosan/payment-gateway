package com.ionic.payment.domain.service;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.model.PaymentStatus;
import com.ionic.payment.domain.ports.out.PaymentEventPublisherPort;
import com.ionic.payment.domain.ports.out.PaymentGatewayIntegrationPort;
import com.ionic.payment.domain.ports.out.PaymentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentProcessorServiceTest {

    @Mock
    private PaymentRepositoryPort paymentRepository;

    @Mock
    private PaymentEventPublisherPort paymentEventPublisher;

    @Mock
    private PaymentGatewayIntegrationPort paymentGatewayIntegration;

    private PaymentProcessorService paymentProcessorService;

    @BeforeEach
    void setUp() {
        paymentProcessorService = new PaymentProcessorService(paymentRepository, paymentEventPublisher, paymentGatewayIntegration);
    }

    @Test
    void shouldProcessPaymentSuccessfully() {
        BigDecimal amount = new BigDecimal("150.00");
        String currency = "BRL";
        String description = "Test Payment";
        String method = "PAYPAL";

        Payment payment = new Payment(amount, currency, description, method);
        
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        Payment result = paymentProcessorService.processPayment(amount, currency, description, method);

        assertNotNull(result);
        assertEquals(amount, result.getAmount());
        
        verify(paymentRepository, atLeast(1)).save(any(Payment.class));
        verify(paymentEventPublisher).publishPaymentCreated(any(Payment.class));
        verify(paymentGatewayIntegration).processPayment(any(Payment.class));
    }

    @Test
    void shouldAutoApproveSmallPayments() {
        BigDecimal amount = new BigDecimal("500.00"); // Less than 1000
        Payment payment = new Payment(amount, "BRL", "Small Payment", "PAYPAL");
        
        // Mock save to return the same payment, but capturing the state changes might be tricky if reference is modified
        // Since the service modifies the object in place, we can verify the end state.
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentProcessorService.processPayment(amount, "BRL", "Small Payment", "PAYPAL");

        assertEquals(PaymentStatus.APPROVED, result.getStatus());
        verify(paymentEventPublisher).publishPaymentStatusChanged(any(Payment.class));
    }

    @Test
    void shouldGetPaymentById() {
        UUID id = UUID.randomUUID();
        Payment payment = new Payment(new BigDecimal("100.00"), "BRL", "Test", "PAYPAL");
        
        when(paymentRepository.findById(id)).thenReturn(Optional.of(payment));

        Payment result = paymentProcessorService.getPaymentById(id);

        assertEquals(payment, result);
    }

    @Test
    void shouldThrowExceptionWhenPaymentNotFound() {
        UUID id = UUID.randomUUID();
        when(paymentRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> paymentProcessorService.getPaymentById(id));
    }
}
