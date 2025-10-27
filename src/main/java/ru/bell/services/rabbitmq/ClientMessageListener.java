package ru.bell.services.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Client;
import ru.bell.repositories.ClientRepositoryJpa;

@Service
public class ClientMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(ClientMessageListener.class);
    private final ClientRepositoryJpa clientRepository;

    public ClientMessageListener(ClientRepositoryJpa clientRepository) {
        this.clientRepository = clientRepository;
    }

    @RabbitListener(queues = "${rabbitmq.client.queue}")
    @Transactional
    public void processClientMessage(Client client) {
        try {
            logger.info("Обработка клиента: {}", client.getPassportNumber());

            if (clientRepository.existsByPassportNumber(client.getPassportNumber())) {
                logger.error("Клиент с паспортом {} уже существует", client.getPassportNumber());
                return;
            }

            Client savedClient = clientRepository.save(client);
            logger.info("Клиент сохранен в базу данных: {}", savedClient.getId());

        } catch (Exception e) {
            logger.error("Ошибка обработки клиента: {}", client.getPassportNumber(), e);
        }
    }
}
