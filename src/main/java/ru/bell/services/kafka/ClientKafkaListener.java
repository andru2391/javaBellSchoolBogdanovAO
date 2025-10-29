package ru.bell.services.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Client;
import ru.bell.repositories.ClientRepositoryJpa;

@Service
public class ClientKafkaListener {

    private static final Logger logger = LoggerFactory.getLogger(ClientKafkaListener.class);
    private final ClientRepositoryJpa clientRepository;

    public ClientKafkaListener(ClientRepositoryJpa clientRepository) {
        this.clientRepository = clientRepository;
    }

    @KafkaListener(topics = "${kafka.topic.clients}", groupId = "clients-group")
    @Transactional
    public void processClientMessage(Client client) {
        try {
            logger.info("Обработка клиента из Kafka: {}", client.getPassportNumber());

            if (clientRepository.existsByPassportNumber(client.getPassportNumber())) {
                logger.error("Клиент с паспортом {} уже существует", client.getPassportNumber());
                return;
            }

            Client savedClient = clientRepository.save(client);
            logger.info("Клиент сохранен в базу данных: {}", savedClient.getId());

        } catch (Exception e) {
            logger.error("Ошибка при обработке клиента: {}", client.getPassportNumber(), e);
        }
    }
}
