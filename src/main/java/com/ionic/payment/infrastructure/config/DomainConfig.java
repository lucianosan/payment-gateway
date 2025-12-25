package com.ionic.payment.infrastructure.config;

import com.ionic.payment.domain.ports.in.ProcessPaymentUseCase;
import com.ionic.payment.domain.ports.out.PaymentEventPublisherPort;
import com.ionic.payment.domain.ports.out.PaymentGatewayIntegrationPort;
import com.ionic.payment.domain.ports.out.PaymentRepositoryPort;
import com.ionic.payment.domain.service.PaymentProcessorService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public ProcessPaymentUseCase processPaymentUseCase(PaymentRepositoryPort repositoryPort,
                                                       PaymentEventPublisherPort eventPublisherPort,
                                                       PaymentGatewayIntegrationPort gatewayIntegrationPort) {
        return new PaymentProcessorService(repositoryPort, eventPublisherPort, gatewayIntegrationPort);
    }
}
