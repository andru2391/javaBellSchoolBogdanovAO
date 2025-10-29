package ru.bell.services.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaSender {

    private static final Logger logger = LoggerFactory.getLogger(KafkaSender.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaSender(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendCarMessage(Object car) {
        kafkaTemplate.send("cars-topic", car);
        logger.info("Сообщение об автомобиле отправлено в Kafka");
    }

    public void sendClientMessage(Object client) {
        kafkaTemplate.send("clients-topic", client);
        logger.info("Сообщение о клиенте отправлено в Kafka");
    }

    public void sendContractMessage(Object contract) {
        kafkaTemplate.send("contracts-topic", contract);
        logger.info("Сообщение о договоре отправлено в Kafka");
    }

    public void sendPaymentMessage(Object payment) {
        kafkaTemplate.send("payments-topic", payment);
        logger.info("Сообщение о платеже отправлено в Kafka");
    }
}
