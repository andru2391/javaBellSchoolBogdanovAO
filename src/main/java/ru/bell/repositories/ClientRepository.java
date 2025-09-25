package ru.bell.repositories;

import ru.bell.database.DatabaseManager;
import ru.bell.model.Client;
import ru.bell.utils.LogUtil;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {
    private final DatabaseManager databaseManager;
    private List<Client> clients;
    private boolean dataLoaded = false;


    public ClientRepository() {
        this.databaseManager = DatabaseManager.getInstance();
        this.clients = new ArrayList<>();



    }

    // Получить всех клиентов
    public List<Client> getAllClients() {
        ensureDataLoaded();
        return new ArrayList<>(clients);
    }

    // Найти клиента по паспорту
    public Client findClientByPassport(String passportNumber) {
        if (passportNumber == null) return null;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");
        ensureDataLoaded();
        for (Client client : clients) {
            if (client.getPassportNumber().equals(cleaned)) {
                return client;
            }
        }
        return null;
    }

    private void ensureDataLoaded() {
        if (!DatabaseManager.getInstance().isInitialized()) {
            DatabaseManager.getInstance().waitForInitialization();
        }
        if (!dataLoaded) {
            loadClientsFromDatabase();
            dataLoaded = true;
        }
    }

    // Найти клиентов по имени
    public List<Client> findClientsByName(String searchTerm) {
        List<Client> result = new ArrayList<>();
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return result;
        }

        String term = searchTerm.toLowerCase().trim();
        ensureDataLoaded();
        for (Client client : clients) {
            if (client.getFullName().toLowerCase().contains(term)) {
                result.add(client);
            }
        }
        return result;
    }


    public boolean isPassportUnique(String passportNumber) {
        if (passportNumber == null) return false;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");

        ensureDataLoaded();

        for (Client client : clients) {
            if (client.getPassportNumber().equals(cleaned)) {
                return false; // Паспорт найден - не уникален
            }
        }
        return true; // Паспорт не найден - уникален
    }


    // Добавить клиента
    public boolean addClient(Client client) {
        if (client == null) return false;
        ensureDataLoaded();
        // Сначала добавляем в БД
        String sql = "INSERT INTO clients (passport_number, full_name, telephone_number) VALUES (?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, client.getPassportNumber());
            stmt.setString(2, client.getFullName());
            stmt.setString(3, client.getTelephoneNumber());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                // Получаем сгенерированный ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        client.setId(generatedKeys.getInt(1));
                        // Затем добавляем в коллекцию
                        clients.add(client);
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при добавлении клиента: {}", e.getMessage());
            System.out.println("Ошибка при добавлении клиента: " + e.getMessage());
        }
        return false;
    }


    // Загрузка всех клиентов из БД в коллекцию
    private void loadClientsFromDatabase() {
        String sql = "SELECT id, passport_number, full_name, telephone_number FROM clients ORDER BY id";

        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
            System.out.println("Загружено клиентов из БД: " + clients.size());

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при загрузке клиентов из БД: {}", e.getMessage());
            System.out.println("Ошибка при загрузке клиентов из БД: " + e.getMessage());
        }
    }

    // Вспомогательный метод для маппинга ResultSet в объект Client
    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setPassportNumber(rs.getString("passport_number"));
        client.setFullName(rs.getString("full_name"));
        client.setTelephoneNumber(rs.getString("telephone_number"));
        return client;
    }

}