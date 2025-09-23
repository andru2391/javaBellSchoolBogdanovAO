package ru.bell.services;

import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.repositories.CarRepository;

import java.util.List;

public class CarService {
    private final CarRepository carRepository;

    public CarService() {
        this.carRepository = new CarRepository();
    }

    // Добавить автомобиль
    public boolean addCar(Car newCar) {
        // Проверка валидности VIN
        if (!isValidVIN(newCar.getVINNumber())) {
            return false;
        }

        // Проверка уникальности VIN
        if (!isVINUnique(newCar.getVINNumber())) {
            return false;
        }

        boolean added = carRepository.addCar(newCar);
        if (added) {
            System.out.println("Автомобиль успешно добавлен: " + newCar.getBrand() + " " + newCar.getModel());
        }
        return added;
    }

    // Получить все автомобили
    public List<Car> getAllCars() {
        return carRepository.getAllCars();
    }

    // Показать автомобили
    public static void showCars(List<Car> cars) {
        for (Car car : cars) {
            System.out.println(car);
        }
    }

    // Поиск автомобилей по критериям
    public List<Car> findCarsByCriteria(String brandFilter, String modelFilter, Integer yearFilter) {
        List<Car> result = carRepository.findCarsByCriteria(brandFilter, modelFilter, yearFilter);
        if (result == null) {
            System.out.println("Автомобили по заданным критериям не найдены");
        }
        return result;
    }

    // Найти автомобиль по VIN
    public Car findCarByVin(String vin) {
        Car car = carRepository.findCarByVin(vin);
        if (car == null) {
            System.out.println("Автомобиль с VIN " + vin + " не найден");
        }
        return car;
    }

    // Проверить уникальность VIN
    public boolean isVINUnique(String vin) {
        boolean isUnique = carRepository.isVINUnique(vin);
        if (!isUnique) {
            System.out.println("Ошибка! VIN не уникален!");
        }
        return isUnique;
    }

    // Валидация VIN
    public static boolean isValidVIN(String vin) {
        String cleaned = vin.replaceAll("[\\s-]", "");
        String VINRegex = "[A-HJ-NPR-Z0-9]{17}";
        boolean isValid = cleaned.matches(VINRegex);
        if (!isValid) {
            System.out.println("VIN не валиден!");
        }
        return isValid;
    }


    public boolean updateCarStatus(String vin, CarStatus newStatus) {
        Car car = carRepository.findCarByVin(vin);
        if (car != null) {
            car.setStatus(newStatus);
            return carRepository.saveCarsToJsonFile();
        }
        return false;
    }
}