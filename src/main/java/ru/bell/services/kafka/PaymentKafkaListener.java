package ru.bell.services.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.PaymentRepositoryJpa;
import ru.bell.services.LeasingContractService;

import java.util.List;

@Service
public class PaymentKafkaListener {

    private static final Logger logger = LoggerFactory.getLogger(PaymentKafkaListener.class);
    private final PaymentRepositoryJpa paymentRepository;
    private final LeasingContractService leasingContractService;

    public PaymentKafkaListener(PaymentRepositoryJpa paymentRepository,
                                LeasingContractService leasingContractService) {
        this.paymentRepository = paymentRepository;
        this.leasingContractService = leasingContractService;
    }

    @KafkaListener(topics = "${kafka.topic.payments}", groupId = "payments-group")
    @Transactional
    public void processPaymentMessage(Payment payment) {
        try {
            logger.info("Обработка платежа из Kafka: договор {}, платеж {}",
                    payment.getContract().getContractNumber(), payment.getPaymentNumber());

            if (!leasingContractService.contractExists(payment.getContract().getContractNumber())) {
                logger.error("Договор {} не найден", payment.getContract().getContractNumber());
                return;
            }

            Payment existingPayment = paymentRepository.findById(payment.getId()).orElse(null);
            if (existingPayment != null && existingPayment.getStatus() == PaymentStatus.PAID) {
                logger.error("Платеж уже оплачен для договора {}, платеж {}",
                        payment.getContract().getContractNumber(), payment.getPaymentNumber());
                return;
            }

            payment.setStatus(PaymentStatus.PAID);
            Payment savedPayment = paymentRepository.save(payment);

            checkAndCloseContractIfAllPaymentsPaid(payment.getContract().getContractNumber());

            logger.info("Платеж сохранен в базу данных: договор {}, платеж {}",
                    savedPayment.getContract().getContractNumber(), savedPayment.getPaymentNumber());

        } catch (Exception e) {
            logger.error("Ошибка при обработке платежа", e);
        }
    }

    private void checkAndCloseContractIfAllPaymentsPaid(String contractNumber) {
        List<Payment> payments = paymentRepository.findByIdContractContractNumber(contractNumber);
        boolean allPaymentsPaid = payments.stream()
                .allMatch(payment -> payment.getStatus() == PaymentStatus.PAID);

        if (allPaymentsPaid) {
            leasingContractService.closeLeasingContract(contractNumber);
            logger.info("Все платежи завершены, договор {} закрыт", contractNumber);
        }
    }
}
