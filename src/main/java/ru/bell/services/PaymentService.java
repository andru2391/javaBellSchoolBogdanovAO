package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.PaymentRepositoryJdbc;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepositoryJdbc paymentRepository;
    private final LeasingContractService leasingContractService;

    public PaymentService(PaymentRepositoryJdbc paymentRepository,
                          LeasingContractService leasingContractService) {
        this.paymentRepository = paymentRepository;
        this.leasingContractService = leasingContractService;
    }

    public Payment registerPayment(String contractNumber, Integer paymentNumber, BigDecimal amount) {
        // Проверяем существование договора
        if (!leasingContractService.contractExists(contractNumber)) {
            throw new IllegalArgumentException("Договор не найден");
        }

        // Ищем платеж
        Payment payment = paymentRepository.findByContractNumberAndPaymentNumber(contractNumber, paymentNumber);
        if (payment == null) {
            throw new IllegalArgumentException("Платеж не найден");
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new IllegalArgumentException("Платеж уже оплачен");
        }

        if (payment.getPaymentSum().compareTo(amount) != 0) {
            throw new IllegalArgumentException("Сумма платежа не соответствует требуемой: " + payment.getPaymentSum());
        }

        // Обновляем статус
        payment.setStatus(PaymentStatus.PAID);
        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentsByContract(String contractNumber) {
        return paymentRepository.findByContractNumber(contractNumber);
    }

    public List<Payment> getPendingPayments(String contractNumber) {
        return paymentRepository.findByContractNumberAndStatus(contractNumber, PaymentStatus.NOT_PAID);
    }

    // Метод для создания графика платежей (вызывается из LeasingContractService)
    public void createPaymentSchedule(String contractNumber, List<Payment> payments) {
        for (Payment payment : payments) {
            Payment newPayment = new Payment(contractNumber, payment.getPaymentNumber(), payment.getPaymentSum());
            paymentRepository.save(newPayment);
        }
    }

    public boolean contractExists(String contractNumber) {
        return leasingContractService.contractExists(contractNumber);
    }
}