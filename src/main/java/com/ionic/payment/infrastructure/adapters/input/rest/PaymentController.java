package com.ionic.payment.infrastructure.adapters.input.rest;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.in.ProcessPaymentUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;

    public PaymentController(ProcessPaymentUseCase processPaymentUseCase) {
        this.processPaymentUseCase = processPaymentUseCase;
    }

    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody PaymentRequest request) {
        Payment payment = processPaymentUseCase.processPayment(
            request.getAmount(),
            request.getCurrency(),
            request.getDescription(),
            request.getMethod()
        );
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPayment(@PathVariable UUID id) {
        Payment payment = processPaymentUseCase.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }
}
