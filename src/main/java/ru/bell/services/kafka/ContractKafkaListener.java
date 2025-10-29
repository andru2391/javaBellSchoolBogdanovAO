package ru.bell.services.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.CarStatus;
import ru.bell.repositories.LeasingContractRepositoryJpa;
import ru.bell.repositories.PaymentRepositoryJpa;
import ru.bell.services.CarService;

@Service
public class ContractKafkaListener {

    private static final Logger logger = LoggerFactory.getLogger(ContractKafkaListener.class);
    private final LeasingContractRepositoryJpa contractRepository;
    private final PaymentRepositoryJpa paymentRepository;
    private final CarService carService;

    public ContractKafkaListener(LeasingContractRepositoryJpa contractRepository,
                                 PaymentRepositoryJpa paymentRepository,
                                 CarService carService) {
        this.contractRepository = contractRepository;
        this.paymentRepository = paymentRepository;
        this.carService = carService;
    }

    @KafkaListener(topics = "${kafka.topic.contracts}", groupId = "contracts-group")
    @Transactional
    public void processContractMessage(LeasingContract contract) {
        try {
            logger.info("Обработка договора из Kafka: {}", contract.getContractNumber());

            if (contractRepository.existsById(contract.getContractNumber())) {
                logger.error("Договор {} уже существует", contract.getContractNumber());
                return;
            }

            LeasingContract savedContract = contractRepository.save(contract);

            for (Payment payment : contract.getPaymentSchedule()) {
                paymentRepository.save(payment);
            }

            carService.updateCarStatus(contract.getCar().getVINNumber(), CarStatus.LEASED);

            logger.info("Договор сохранен в базу данных: {}", savedContract.getContractNumber());

        } catch (Exception e) {
            logger.error("Ошибка при обработке договора: {}", contract.getContractNumber(), e);
        }
    }
}