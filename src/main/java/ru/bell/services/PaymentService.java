package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.response.LeasingContractResponse;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.LeasingContractRepositoryJson;
import ru.bell.repositories.PaymentRepositoryJpa;
import ru.bell.services.rabbitmq.RabbitMQSender;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepositoryJpa paymentRepository;
    private final LeasingContractService leasingContractService;
    private final RabbitMQSender rabbitMQSender;


    public PaymentService(PaymentRepositoryJpa paymentRepository,
                          LeasingContractService leasingContractService,
                          LeasingContractRepositoryJson leasingContractRepositoryJson,
                          RabbitMQSender rabbitMQSender) {
        this.paymentRepository = paymentRepository;
        this.leasingContractService = leasingContractService;
        this.rabbitMQSender = rabbitMQSender;
    }


    public void registerPayment(String contractNumber, Integer paymentNumber, BigDecimal amount) {
        if (!leasingContractService.contractExists(contractNumber)) {
            throw new IllegalArgumentException("Договор не найден");
        }

        Payment payment = paymentRepository.findByIdContractContractNumberAndIdPaymentNumber(contractNumber, paymentNumber);
        if (payment == null) {
            throw new IllegalArgumentException("Платеж не найден");
        }

        // Проверяем сумму платежа
        if (payment.getPaymentSum().compareTo(amount) != 0) {
            throw new IllegalArgumentException("Сумма платежа не соответствует требуемой: " + payment.getPaymentSum());
        }

        rabbitMQSender.sendPaymentMessage(payment);
    }




    public List<Payment> getPaymentsByContract(String contractNumber) {
        return paymentRepository.findByIdContractContractNumber(contractNumber);
    }

    public List<Payment> getPendingPayments(String contractNumber) {
        return paymentRepository.findByIdContractContractNumberAndStatus(contractNumber, PaymentStatus.NOT_PAID);
    }

    private void checkAndCloseContractIfAllPaymentsPaid(String contractNumber) {
        // Получаем все платежи по договору
        List<Payment> payments = paymentRepository.findByIdContractContractNumber(contractNumber);

        // Проверяем что ВСЕ платежи оплачены
        boolean allPaymentsPaid = payments.stream()
                .allMatch(payment -> payment.getStatus() == PaymentStatus.PAID);

        if (allPaymentsPaid) {
            // Закрываем договор
            leasingContractService.closeLeasingContract(contractNumber);
        }
    }

    public boolean contractExists(String contractNumber) {
        return leasingContractService.contractExists(contractNumber);
    }
}