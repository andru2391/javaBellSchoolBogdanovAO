package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.repositories.CarRepository;

import java.util.List;

@Service
@Transactional
public class CarService {

    private final CarRepository carRepository;


    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // Добавить автомобиль
    public Car addCar(Car newCar) {
        // Проверка валидности VIN
        if (!isValidVIN(newCar.getVINNumber())) {
            throw new IllegalArgumentException("Невалидный VIN: " + newCar.getVINNumber());
        }

        // Проверка уникальности VIN
        if (!isVINUnique(newCar.getVINNumber())) {
            throw new IllegalArgumentException("VIN не уникален: " + newCar.getVINNumber());
        }

        // Сохраняем и возвращаем объект
        return carRepository.save(newCar);
    }

    // Получить все автомобили
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    // Поиск автомобилей по критериям
    public List<Car> findCarsByCriteria(String brand, String model, Integer year) {
        List<Car> result = carRepository.findByBrandAndModelAndYearOfManufacture(brand, model, year);
        return result;
    }

    // Найти автомобиль по VIN
    public Car findCarByVin(String vin) {
        return carRepository.findById(vin)
                .orElse(null); // Spring Data возвращает Optional
    }

    // Проверить уникальность VIN
    public boolean isVINUnique(String vin) {
        return !carRepository.existsByVINNumber(vin);
    }

    // Валидация VIN
    public boolean isValidVIN(String vin) {
        String cleaned = vin.replaceAll("[\\s-]", "");
        String VINRegex = "[A-HJ-NPR-Z0-9]{17}";
        return cleaned.matches(VINRegex);
    }

    // Обновить статус автомобиля
    public Car updateCarStatus(String vin, CarStatus newStatus) {
        Car car = findCarByVin(vin);
        if (car == null) {
            throw new IllegalArgumentException("Автомобиль с VIN " + vin + " не найден");
        }

        car.setStatus(newStatus);
        return carRepository.save(car);
    }

    // Дополнительный метод для получения доступных автомобилей
    public List<Car> findAvailableCars() {
        return carRepository.findByStatus(CarStatus.AVAILABLE);
    }
}
