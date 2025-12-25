package com.ionic.payment.infrastructure.adapters.output.persistence;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.out.PaymentRepositoryPort;
import com.ionic.payment.infrastructure.adapters.output.persistence.entity.PaymentEntity;
import com.ionic.payment.infrastructure.adapters.output.persistence.repository.SpringDataPaymentRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final SpringDataPaymentRepository repository;

    public PaymentPersistenceAdapter(SpringDataPaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity entity = toEntity(payment);
        PaymentEntity savedEntity = repository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private PaymentEntity toEntity(Payment payment) {
        return new PaymentEntity(
            payment.getId(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getDescription(),
            payment.getMethod(),
            payment.getStatus(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }

    private Payment toDomain(PaymentEntity entity) {
        return new Payment(
            entity.getId(),
            entity.getAmount(),
            entity.getCurrency(),
            entity.getDescription(),
            entity.getMethod(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
