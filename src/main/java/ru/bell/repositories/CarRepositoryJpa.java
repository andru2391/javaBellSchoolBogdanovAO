package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;

import java.util.List;

@Repository
public interface CarRepositoryJpa extends JpaRepository<Car, String> {

    // Автомобили по марке, модели и году
    List<Car> findByBrandAndModelAndYearOfManufacture(String brand, String model, int yearOfManufacture);

    // Автомобили по статусу
    List<Car> findByStatus(CarStatus status);

}