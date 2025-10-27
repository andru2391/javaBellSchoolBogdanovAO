package ru.bell.services.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQSender {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQSender.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    public RabbitMQSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendCarMessage(Object car) {
        rabbitTemplate.convertAndSend(exchange, "car.create", car);
        logger.info("Сообщение с машиной отправлено в RabbitMQ");
    }

    public void sendClientMessage(Object client) {
        rabbitTemplate.convertAndSend(exchange, "client.create", client);
        logger.info("Сообщение с клиентом отправлено в RabbitMQ");
    }

    public void sendContractMessage(Object contract) {
        rabbitTemplate.convertAndSend(exchange, "contract.create", contract);
        logger.info("Сообщение с договором отправлено в RabbitMQ");
    }

    public void sendPaymentMessage(Object payment) {
        rabbitTemplate.convertAndSend(exchange, "payment.create", payment);
        logger.info("Сообщение с платежом отправлено в RabbitMQ");
    }
}
