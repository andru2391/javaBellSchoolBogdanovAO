package ru.bell.repositories;


import ru.bell.database.DatabaseManager;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.utils.LogUtil;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CarRepository {
    private List<Car> cars;
    private final DatabaseManager databaseManager;
    private boolean dataLoaded = false;

    public CarRepository() {
        this.cars = new ArrayList<>();
        this.databaseManager = DatabaseManager.getInstance(); // Инициализируем
    }

    // Добавить автомобиль
    public boolean addCar(Car newCar) {
        ensureDataLoaded();
        // Сначала добавляем в БД
        String sql = "INSERT INTO cars (vin, brand, model, year_of_manufacture, price, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newCar.getVINNumber());
            stmt.setString(2, newCar.getBrand());
            stmt.setString(3, newCar.getModel());
            stmt.setInt(4, newCar.getYearOfManufacture());
            stmt.setBigDecimal(5, newCar.getPrice());
            stmt.setString(6, newCar.getStatus().name());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                cars.add(newCar); // Затем добавляем в коллекцию
                return true;
            }

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при добавлении автомобиля в БД: {} {}",newCar.getVINNumber(), e.getMessage());
            System.out.println("Ошибка при добавлении автомобиля в БД: " + e.getMessage());

        }
        return false;
    }

    // Получить все автомобили
    public List<Car> getAllCars() {
        ensureDataLoaded();
        return new ArrayList<>(cars);
    }


    private void ensureDataLoaded() {
        if (!DatabaseManager.getInstance().isInitialized()) {
            DatabaseManager.getInstance().waitForInitialization();
        }
        if (!dataLoaded) {
            loadCarsFromDatabase();
            dataLoaded = true;
        }
    }

    // Поиск автомобилей по критериям
    public List<Car> findCarsByCriteria(String brandFilter, String modelFilter, Integer yearFilter) {
        ensureDataLoaded();
        List<Car> result = cars.stream()
                .filter(car -> (car.getBrand().equalsIgnoreCase(brandFilter)))
                .filter(car -> (car.getModel().equalsIgnoreCase(modelFilter)))
                .filter(car -> (car.getYearOfManufacture() == yearFilter))
                .collect(Collectors.toList());

        return result.isEmpty() ? new ArrayList<>() : result;
    }

    // Найти автомобиль по VIN
    public Car findCarByVin(String vin) {
        ensureDataLoaded();
        return cars.stream()
                .filter(car -> car.getVINNumber().equalsIgnoreCase(vin))
                .findFirst()
                .orElse(null);
    }

    // Проверить уникальность VIN
    public boolean isVINUnique(String vin) {
        ensureDataLoaded();
        return cars.stream().noneMatch(car -> car.getVINNumber().equalsIgnoreCase(vin));
    }

    private void loadCarsFromDatabase() {
        databaseManager.waitForInitialization();
        cars = new ArrayList<>();
        String sql = "SELECT * FROM cars";

        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Car car = new Car(
                        rs.getString("vin"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getInt("year_of_manufacture"),
                        rs.getBigDecimal("price"),
                        CarStatus.valueOf(rs.getString("status"))
                );
                cars.add(car);
            }

            System.out.println("Загружено автомобилей из БД: " + cars.size());

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при загрузке автомобилей из БД: {}", e.getMessage());
            System.out.println("Ошибка при загрузке автомобилей из БД: " + e.getMessage());
            cars = new ArrayList<>();
        }
    }

    public boolean updateCarStatus(String vin, CarStatus newStatus) {
        ensureDataLoaded();
        // Обновляем в БД
        String sql = "UPDATE cars SET status = ? WHERE vin = ?";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setString(2, vin);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Обновляем в коллекции
                Car car = findCarByVin(vin);
                if (car != null) {
                    car.setStatus(newStatus);
                }
                return true;
            }

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при обновлении статуса автомобиля: {}", e.getMessage());
            System.out.println("Ошибка при обновлении статуса автомобиля: " + e.getMessage());
        }

        return false;
    }


}
