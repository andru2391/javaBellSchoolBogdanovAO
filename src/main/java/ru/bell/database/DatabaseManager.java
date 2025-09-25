package ru.bell.database;

import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;

public class DatabaseManager {
    private static DatabaseManager instance;
    private final HikariDataSource dataSource;
    private final String url;
    private final String databaseName;
    private final String username;
    private final String password;
    private volatile boolean initialized = false;

    private DatabaseManager(String url, String databaseName, String username, String password) {
        this.url = url;
        this.databaseName = databaseName;
        this.username = username;
        this.password = password;

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(url + databaseName);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setMaximumPoolSize(10);
        ds.setMinimumIdle(2);
        ds.setConnectionTimeout(30000);

        this.dataSource = ds;
        initializeInBackground();
    }


    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager(
                            DatabaseConfig.getUrl(),
                            DatabaseConfig.getDatabaseName(),
                            DatabaseConfig.getUsername(),
                            DatabaseConfig.getPassword()
                    );
                }
            }
        }
        return instance;
    }

    private void initializeInBackground() {
        Thread initThread = new Thread(() -> {
            initializeDatabase();
            initialized = true;
            System.out.println("БД инициализирована в фоне");
        });
        initThread.setDaemon(true);
        initThread.start();
    }


    public void waitForInitialization() {
        while (!initialized) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {

            }
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection(); // Из пула
    }

    // Метод для получения соединения с системной БД (для создания основной БД)
    private Connection getSystemConnection() throws SQLException {
        return DriverManager.getConnection(url + "postgres", username, password);
    }

    private void initializeDatabase() {
        createDatabaseIfNotExists();
        createTablesIfNotExist();
    }

    private void createDatabaseIfNotExists() {
        try (Connection conn = getSystemConnection()) {

            String checkDbSql = "SELECT 1 FROM pg_database WHERE datname = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkDbSql)) {

                checkStmt.setString(1, databaseName); // Безопасная подстановка
                ResultSet resultSet = checkStmt.executeQuery();

                if (!resultSet.next()) {
                    createDatabaseSafely(conn);
                }
            }

        } catch (SQLException e) {
            System.out.println("Ошибка при создании БД: " + e.getMessage());
        }
    }


    private void createDatabaseSafely(Connection conn) throws SQLException {
        // Разрешаем только безопасные имена
        if (!databaseName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
            throw new SQLException("Invalid database name");
        }

        String sql = "CREATE DATABASE " + databaseName; // После валидации безопасно
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private void createTablesIfNotExist() {
        String createClientsTable = """
            CREATE TABLE IF NOT EXISTS clients (
                id SERIAL PRIMARY KEY,
                passport_number VARCHAR(10) UNIQUE NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                telephone_number VARCHAR(20) NOT NULL
            )
            """;

        String createCarsTable = """
            CREATE TABLE IF NOT EXISTS cars (
                vin VARCHAR(17) PRIMARY KEY,
                brand VARCHAR(50) NOT NULL,
                model VARCHAR(50) NOT NULL,
                year_of_manufacture INTEGER NOT NULL,
                price DECIMAL(15,2) NOT NULL,
                status VARCHAR(20) DEFAULT 'AVAILABLE'
            )
            """;

        String createPaymentsTable = """
            CREATE TABLE IF NOT EXISTS payments (
                contract_number VARCHAR(20) NOT NULL,
                payment_number INTEGER NOT NULL,
                amount DECIMAL(15,2) NOT NULL,
                status VARCHAR(20) DEFAULT 'NOT_PAID',
                PRIMARY KEY (contract_number, payment_number)
            )
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createClientsTable);
            stmt.execute(createCarsTable);
            stmt.execute(createPaymentsTable);
            System.out.println("\nТаблицы созданы/проверены");

        } catch (SQLException e) {
            System.out.println("Ошибка при создании таблиц: " + e.getMessage());
        }
    }

    // Метод для закрытия пула соединений при завершении приложения
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Пул соединений закрыт");
        }
    }

}