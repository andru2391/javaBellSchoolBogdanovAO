package ru.bell.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.entities.Client;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class ClientService {
    private static final String CLIENTS_JSON_FILE = "clients.json";
    private CopyOnWriteArrayList<Client> clients;
    private final ObjectMapper objectMapper;

    // Флаг для отслеживания загрузки
    private volatile boolean isLoading = false;
    // Executor для фоновой загрузки
    private final ExecutorService executor;

    public ClientService(ExecutorService sharedExecutor) {
        this.executor = sharedExecutor;
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        loadClientsFromJsonFileAsync();
    }


    private void loadClientsFromJsonFileAsync() {
        isLoading = true;

        executor.execute(() -> {
            try {
                System.out.println("Загрузка клиентов начата в потоке: " +
                        Thread.currentThread().getName());

                File file = new File(CLIENTS_JSON_FILE);
                if (!file.exists() || file.length() == 0) {
                    clients = new CopyOnWriteArrayList<>();
                    System.out.println("Файл клиентов не существует или пуст.");
                    isLoading = false;
                    return;
                }

                Client[] clientsArray = objectMapper.readValue(file, Client[].class);
                if (clientsArray != null) {
                    clients = new CopyOnWriteArrayList<>(Arrays.asList(clientsArray));
                    System.out.println("Клиенты загружены! Клиентов: " + clients.size());
                } else {
                    clients = new CopyOnWriteArrayList<>();
                }

            } catch (IOException e) {
                System.out.println("Ошибка при загрузке клиентов: " + e.getMessage());
                clients = new CopyOnWriteArrayList<>();
            } finally {
                isLoading = false;
            }
        });
    }

    public boolean getLoadStatus(){
        return isLoading;
    }

    // Проверка статуса загрузки с выводом сообщения
    private boolean isLoading() {
        if (isLoading) {
            System.out.println("Данные клиентов еще загружаются, пожалуйста, подождите...");
            return true;
        }
        return false;
    }

    // Добавить нового клиента
    public boolean addClient(Client client) {
        if (isLoading()) {
            return false;
        }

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
        try {
            boolean saved = saveClientsToJSONFileAsync().get();
            if (saved) {
                System.out.println("Клиент успешно добавлен: " + client.getFullName());
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // Проверка существования паспорта
    private boolean isPassportExists(String passportNumber) {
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
        if (isLoading()) {
            return;
        }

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
        if (isLoading()) {
            return new ArrayList<>();
        }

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
        if (isLoading()) {
            return null;
        }

        if (passportNumber == null) {
            return null;
        }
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


    public Future<Boolean> saveClientsToJSONFileAsync() {
        return executor.submit(() -> {
            try {
                objectMapper.writeValue(new File(CLIENTS_JSON_FILE), clients);
                return true;
            } catch (IOException e) {
                System.out.println("Ошибка при сохранении клиентов: " + e.getMessage());
                return false;
            }
        });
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
