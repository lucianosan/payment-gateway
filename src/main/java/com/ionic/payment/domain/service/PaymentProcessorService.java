package com.ionic.payment.domain.service;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.in.ProcessPaymentUseCase;
import com.ionic.payment.domain.ports.out.PaymentEventPublisherPort;
import com.ionic.payment.domain.ports.out.PaymentGatewayIntegrationPort;
import com.ionic.payment.domain.ports.out.PaymentRepositoryPort;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentProcessorService implements ProcessPaymentUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final PaymentEventPublisherPort paymentEventPublisher;
    private final PaymentGatewayIntegrationPort paymentGatewayIntegration;

    public PaymentProcessorService(PaymentRepositoryPort paymentRepository, 
                                   PaymentEventPublisherPort paymentEventPublisher,
                                   PaymentGatewayIntegrationPort paymentGatewayIntegration) {
        this.paymentRepository = paymentRepository;
        this.paymentEventPublisher = paymentEventPublisher;
        this.paymentGatewayIntegration = paymentGatewayIntegration;
    }

    @Override
    public Payment processPayment(BigDecimal amount, String currency, String description, String method) {
        // 1. Cria o Objeto de Domínio de Pagamento
        Payment payment = new Payment(amount, currency, description, method);
        
        // 2. Persiste o Estado Inicial (PENDENTE)
        Payment savedPayment = paymentRepository.save(payment);
        
        // 3. Publica o Evento "Pagamento Criado"
        paymentEventPublisher.publishPaymentCreated(savedPayment);
        
        // 4. Chama o Gateway Externo (PayPal, MercadoPago, etc.)
        // É aqui que o padrão Strategy no adaptador brilhará
        try {
            paymentGatewayIntegration.processPayment(savedPayment);
        } catch (Exception e) {
            // Registra erro, talvez definir status como ERRO
            // Por enquanto, assumimos que a integração atualiza o status do pagamento ou lança exceção
        }
        
        // Atualiza do BD ou assume que a integração o modificou
        // Como nossa porta de integração simples retorna void, assumimos que pode ter efeitos colaterais
        // OU apenas simulamos a lógica aqui se a integração for síncrona.
        
        // Simulação por enquanto (se não for tratado pelo callback assíncrono da porta de integração)
        if (savedPayment.getStatus() == com.ionic.payment.domain.model.PaymentStatus.PENDING) {
             if (amount.compareTo(new BigDecimal("1000")) < 0) {
                savedPayment.approve();
            }
        }
        
        Payment updatedPayment = paymentRepository.save(savedPayment);
        
        if (updatedPayment.getStatus() != com.ionic.payment.domain.model.PaymentStatus.PENDING) {
            paymentEventPublisher.publishPaymentStatusChanged(updatedPayment);
        }
        
        return updatedPayment;
    }

    @Override
    public Payment getPaymentById(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + id));
    }
}
