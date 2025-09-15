package ru.bell.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.entities.Client;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClientService {
    private static final String CLIENTS_JSON_FILE = "clients.json";
    private List<Client> clients;
    private final ObjectMapper objectMapper;

    public ClientService() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.clients = loadClientsJSONFromFile();
    }

    // Добавить нового клиента
    public boolean addClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Клиент не может быть null");
        }

        // Проверяем валидность паспорта
        if (!isValidPassport(client.getPassportNumber())) {
            System.out.println("Ошибка: Неверный формат паспорта");
            return false;
        }

        // Проверяем уникальность паспорта
        if (isPassportExists(client.getPassportNumber())) {
            System.out.println("Ошибка: Клиент с паспортом " + client.getPassportNumber() + " уже существует");
            return false;
        }

        // Проверяем валидность телефона
        if (!isValidPhone(client.getTelephoneNumber())) {
            System.out.println("Ошибка: Неверный формат телефона");
            return false;
        }

        clients.add(client);
        boolean saved = saveClientsToJSONFile();
        if (saved) {
            System.out.println("Клиент успешно добавлен: " + client.getFullName());
        }
        return saved;
    }

    // Проверка существования паспорта
    public boolean isPassportExists(String passportNumber) {
        return clients.stream()
                .anyMatch(client -> client.getPassportNumber().equals(passportNumber));
    }

    // Валидация паспорта
    private boolean isValidPassport(String passportNumber) {
        if (passportNumber == null) return false;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");
        return cleaned.matches("[0-9]{10}");
    }

    // Валидация телефона
    private boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String cleaned = phone.replaceAll("[\\s()\\-]", "");
        return cleaned.matches("\\+\\d{1,3}\\d{10}");
    }

    // Просмотреть список клиентов
    public void displayAllClients() {
        if (clients.isEmpty()) {
            System.out.println("Список клиентов пуст");
            return;
        }

        System.out.println("=== СПИСОК КЛИЕНТОВ ===");
        for (int i = 0; i < clients.size(); i++) {
            Client client = clients.get(i);
            System.out.printf("%d. %s (паспорт: %s, тел: %s)%n",
                    i + 1,
                    client.getFullName(),
                    client.getPassportNumber(),
                    client.getTelephoneNumber());
        }
    }

    // Найти клиента по ФИО
    public List<Client> findClientsByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String term = searchTerm.toLowerCase().trim();
        return clients.stream()
                .filter(client -> client.getFullName().toLowerCase().contains(term))
                .collect(Collectors.toList());
    }

    // Найти клиента по паспорту
    public Client findClientByPassport(String passportNumber) {
        if (passportNumber == null) return null;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");

        return clients.stream()
                .filter(client -> client.getPassportNumber().equals(cleaned))
                .findFirst()
                .orElse(null);
    }

    // Работа с файлом
    private List<Client> loadClientsJSONFromFile() {
        File file = new File(CLIENTS_JSON_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            Client[] clientsArray = objectMapper.readValue(file, Client[].class);
            if (clientsArray != null) {
                return new ArrayList<>(List.of(clientsArray));
            }
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке клиентов: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    private boolean saveClientsToJSONFile() {
        try {
            objectMapper.writeValue(new File(CLIENTS_JSON_FILE), clients);
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении клиентов: " + e.getMessage());
            return false;
        }
    }


}
