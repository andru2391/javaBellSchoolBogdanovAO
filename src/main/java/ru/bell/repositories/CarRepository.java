package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, String> {
    List<Car> findByBrandAndModelAndYearOfManufacture(String brand, String model, int year);
    List<Car> findByStatus(CarStatus status);
    boolean existsByVINNumber(String vin);
}