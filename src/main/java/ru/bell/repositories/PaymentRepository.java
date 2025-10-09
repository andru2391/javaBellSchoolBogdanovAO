package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByContractNumber(String contractNumber);

    Payment findByContractNumberAndPaymentNumber(String contractNumber, int paymentNumber);

    List<Payment> findByContractNumberAndStatus(String contractNumber, PaymentStatus status);
}
