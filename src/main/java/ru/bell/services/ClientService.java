package ru.bell.services;

import ru.bell.model.Client;
import ru.bell.repositories.ClientRepository;
import ru.bell.utils.LogUtil;

import java.util.List;

public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public ClientService() {
        this.clientRepository = new ClientRepository();
    }

    // Добавить нового клиента
    public boolean addClient(Client client) {
        if (client == null) {
            LogUtil.ERROR_LOGGER.error("Клиент не может быть null: {}", client);
            throw new IllegalArgumentException("Клиент не может быть null");
        }

        // Валидация паспорта
        if (!isValidPassport(client.getPassportNumber())) {
            return false;
        }

        // Валидация телефона
        if (!isValidPhone(client.getTelephoneNumber())) {
            return false;
        }

        // Проверка уникальности паспорта
        if (!isPassportUnique(client.getPassportNumber())) {
            return false;
        }

        // Сохранение клиента
        boolean saved = clientRepository.addClient(client);
        if (saved) {
            System.out.println("Клиент успешно добавлен: " + client.getFullName());
        }
        return saved;
    }

    // Проверка существования паспорта
    public boolean isPassportUnique(String passportNumber) {
        boolean unique = clientRepository.isPassportUnique(passportNumber);
        if (!unique) {
            LogUtil.ERROR_LOGGER.error("Паспорт не уникален: {}", passportNumber);
            System.out.println("Ошибка! Паспорт не уникален!");
        }
        return unique;
    }

    // Валидация паспорта
    public boolean isValidPassport(String passportNumber) {
        if (passportNumber == null) return false;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");
        boolean valid = cleaned.matches("[0-9]{10}");
        if (!valid) {
            LogUtil.ERROR_LOGGER.error("Паспорт не валиден: {}", passportNumber);
            System.out.println("Ошибка! Паспорт не валиден!");
        }
        return valid;
    }

    // Валидация телефона
    public boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String cleaned = phone.replaceAll("[\\s()\\-]", "");
        boolean valid = cleaned.matches("\\+\\d{1}\\d{10}");
        if (!valid) {
            LogUtil.ERROR_LOGGER.error("Телефон не валиден: {}", phone);
            System.out.println("Ошибка! Телефон не валиден!");
        }
        return valid;
    }

    // Просмотреть список клиентов
    public void displayAllClients() {
        List<Client> clients = clientRepository.getAllClients();

        if (clients.isEmpty()) {
            System.out.println("Список клиентов пуст");
            return;
        }

        System.out.println("=== СПИСОК КЛИЕНТОВ ===");
        for (int i = 0; i < clients.size(); i++) {
            Client client = clients.get(i);
            System.out.printf("%d. %s (паспорт: %s, тел: %s, ID: %d)%n",
                    i + 1,
                    client.getFullName(),
                    client.getPassportNumber(),
                    client.getTelephoneNumber(),
                    client.getId());
        }
    }

    // Найти клиента по ФИО
    public List<Client> findClientsByName(String searchTerm) {
        return clientRepository.findClientsByName(searchTerm);
    }

    // Найти клиента по паспорту
    public Client findClientByPassport(String passportNumber) {
        return clientRepository.findClientByPassport(passportNumber);
    }
}
