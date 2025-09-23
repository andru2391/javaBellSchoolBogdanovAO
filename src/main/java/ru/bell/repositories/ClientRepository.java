package ru.bell.repositories;

import ru.bell.model.Client;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {
    private static final String CLIENTS_JSON_FILE = "data/clients.json";
    private List<Client> clients;
    private final ObjectMapper objectMapper;

    public ClientRepository() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.clients = loadClientsFromJsonFile();
    }

    // Получить всех клиентов
    public List<Client> getAllClients() {
        return new ArrayList<>(clients);
    }

    // Найти клиента по паспорту
    public Client findClientByPassport(String passportNumber) {
        if (passportNumber == null) return null;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");

        for (Client client : clients) {
            if (client.getPassportNumber().equals(cleaned)) {
                return client;
            }
        }
        return null;
    }

    // Найти клиентов по имени
    public List<Client> findClientsByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String term = searchTerm.toLowerCase().trim();
        List<Client> result = new ArrayList<>();

        for (Client client : clients) {
            if (client.getFullName().toLowerCase().contains(term)) {
                result.add(client);
            }
        }
        return result;
    }

    // Добавить клиента
    public boolean addClient(Client client) {
        if (client == null) return false;

        // Генерируем ID
        int newId = generateNewId();
        client.setId(newId);

        clients.add(client);
        return saveClientsToJsonFile();
    }

    // Проверить уникальность паспорта
    public boolean isPassportUnique(String passportNumber) {
        boolean unique = clients.stream()
                .noneMatch(client -> client.getPassportNumber().equals(passportNumber));
        if (unique) {
            return true;
        }
        return false;
    }

    // Генерация нового ID
    private int generateNewId() {
        if (clients.isEmpty()) {
            return 1;
        }

        int maxId = 0;
        for (Client client : clients) {
            if (client.getId() > maxId) {
                maxId = client.getId();
            }
        }
        return maxId + 1;
    }

    // Загрузка из файла
    private List<Client> loadClientsFromJsonFile() {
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

    // Сохранение в файл
    private boolean saveClientsToJsonFile() {
        try {
            objectMapper.writeValue(new File(CLIENTS_JSON_FILE), clients);
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении клиентов: " + e.getMessage());
            return false;
        }
    }
}