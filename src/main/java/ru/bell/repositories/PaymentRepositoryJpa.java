package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;

import java.util.List;

@Repository
public interface PaymentRepositoryJpa extends JpaRepository<Payment, Payment.PaymentId> {

    // Все платежи по договору
    List<Payment> findByIdContractContractNumber(String contractNumber);

    // Платежи по договору и статусу
    List<Payment> findByIdContractContractNumberAndStatus(String contractNumber, PaymentStatus status);

    // Найти конкретный платеж
    Payment findByIdContractContractNumberAndIdPaymentNumber(String contractNumber, Integer paymentNumber);
}