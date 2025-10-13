package ru.bell.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class CarRepositoryJdbc {
    private final JdbcTemplate jdbcTemplate;

    public CarRepositoryJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper для преобразования ResultSet в Car
    private RowMapper<Car> carRowMapper = new RowMapper<Car>() {
        @Override
        public Car mapRow(ResultSet rs, int rowNum) throws SQLException {
            Car car = new Car();
            car.setVINNumber(rs.getString("vin"));
            car.setBrand(rs.getString("brand"));
            car.setModel(rs.getString("model"));
            car.setYearOfManufacture(rs.getInt("year_of_manufacture"));
            car.setPrice(rs.getBigDecimal("price"));
            car.setStatus(CarStatus.valueOf(rs.getString("status")));
            return car;
        }
    };

    // Сохранить автомобиль (INSERT или UPDATE)
    public Car save(Car car) {
        String sql = "INSERT INTO cars (vin, brand, model, year_of_manufacture, price, status) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (vin) DO UPDATE SET " +
                "brand = EXCLUDED.brand, " +
                "model = EXCLUDED.model, " +
                "year_of_manufacture = EXCLUDED.year_of_manufacture, " +
                "price = EXCLUDED.price, " +
                "status = EXCLUDED.status";

        jdbcTemplate.update(sql,
                car.getVINNumber(),
                car.getBrand(),
                car.getModel(),
                car.getYearOfManufacture(),
                car.getPrice(),
                car.getStatus().toString());

        return car;
    }

    // Найти по VIN
    public Car findByVin(String vin) {
        String sql = "SELECT * FROM cars WHERE vin = ?";
        try {
            return jdbcTemplate.queryForObject(sql, carRowMapper, vin);
        } catch (Exception e) {
            return null; // если не найден
        }
    }

    // Все автомобили
    public List<Car> findAll() {
        String sql = "SELECT * FROM cars";
        return jdbcTemplate.query(sql, carRowMapper);
    }

    // Поиск по критериям (аналог findByBrandAndModelAndYearOfManufacture)
    public List<Car> findByBrandModelYear(String brand, String model, int year) {
        String sql = "SELECT * FROM cars WHERE brand = ? AND model = ? AND year_of_manufacture = ?";
        return jdbcTemplate.query(sql, carRowMapper, brand, model, year);
    }

    // По статусу (аналог findByStatus)
    public List<Car> findByStatus(CarStatus status) {
        String sql = "SELECT * FROM cars WHERE status = ?";
        return jdbcTemplate.query(sql, carRowMapper, status.toString());
    }

    // Проверка существования VIN
    public boolean existsByVin(String vin) {
        String sql = "SELECT COUNT(*) FROM cars WHERE vin = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, vin);
        return count != null && count > 0;
    }

    // Удалить по VIN
    public void deleteByVin(String vin) {
        String sql = "DELETE FROM cars WHERE vin = ?";
        jdbcTemplate.update(sql, vin);
    }

    // Обновить статус
    public void updateStatus(String vin, CarStatus status) {
        String sql = "UPDATE cars SET status = ? WHERE vin = ?";
        jdbcTemplate.update(sql, status.toString(), vin);
    }
}