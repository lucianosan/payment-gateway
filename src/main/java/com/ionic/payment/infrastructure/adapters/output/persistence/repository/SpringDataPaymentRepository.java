package com.ionic.payment.infrastructure.adapters.output.persistence.repository;

import com.ionic.payment.infrastructure.adapters.output.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SpringDataPaymentRepository extends JpaRepository<PaymentEntity, UUID> {
}
