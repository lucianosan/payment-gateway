package com.ionic.payment.infrastructure.adapters.output.event;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.out.PaymentEventPublisherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaPaymentProducer implements PaymentEventPublisherPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${kafka.topic.payment-created:payment-created}")
    private String paymentCreatedTopic;
    
    @Value("${kafka.topic.payment-status:payment-status}")
    private String paymentStatusTopic;

    public KafkaPaymentProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishPaymentCreated(Payment payment) {
        // Em uma aplicação real, mapearíamos o domínio para um DTO de evento
        kafkaTemplate.send(paymentCreatedTopic, payment.getId().toString(), payment);
        System.out.println("Published Payment Created Event: " + payment.getId());
    }

    @Override
    public void publishPaymentStatusChanged(Payment payment) {
        kafkaTemplate.send(paymentStatusTopic, payment.getId().toString(), payment);
        System.out.println("Published Payment Status Changed Event: " + payment.getId() + " Status: " + payment.getStatus());
    }
}
