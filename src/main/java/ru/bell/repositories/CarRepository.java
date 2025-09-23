package ru.bell.repositories;


import ru.bell.model.Car;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CarRepository {
    private static final String CAR_JSON_FILE_PATH = "data/cars.json";
    private List<Car> cars;
    private final ObjectMapper objectMapper;

    public CarRepository() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        loadCarsFromJsonFile();
    }

    // Добавить автомобиль
    public boolean addCar(Car newCar) {
        cars.add(newCar);
        return saveCarsToJsonFile();
    }

    // Получить все автомобили
    public List<Car> getAllCars() {
        return new ArrayList<>(cars);
    }

    // Поиск автомобилей по критериям
    public List<Car> findCarsByCriteria(String brandFilter, String modelFilter, Integer yearFilter) {
        List<Car> result = cars.stream()
                .filter(car -> (car.getBrand().equalsIgnoreCase(brandFilter)))
                .filter(car -> (car.getModel().equalsIgnoreCase(modelFilter)))
                .filter(car -> (car.getYearOfManufacture() == yearFilter))
                .collect(Collectors.toList());

        return result.isEmpty() ? null : result;
    }

    // Найти автомобиль по VIN
    public Car findCarByVin(String vin) {
        return cars.stream()
                .filter(car -> car.getVINNumber().equalsIgnoreCase(vin))
                .findFirst()
                .orElse(null);
    }

    // Проверить уникальность VIN
    public boolean isVINUnique(String vin) {
        return cars.stream().noneMatch(car -> car.getVINNumber().equalsIgnoreCase(vin));
    }

    // Загрузка из файла
    private void loadCarsFromJsonFile() {
        File file = new File(CAR_JSON_FILE_PATH);

        if (!file.exists() || file.length() == 0) {
            cars = new ArrayList<>();
            return;
        }

        try {
            Car[] carsArray = objectMapper.readValue(file, Car[].class);
            if (carsArray != null) {
                cars = new ArrayList<>(Arrays.asList(carsArray));
            } else {
                cars = new ArrayList<>();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении JSON файла: " + e.getMessage());
            cars = new ArrayList<>();
        }
    }

    // Сохранение в файл
    public boolean saveCarsToJsonFile() {
        try {
            objectMapper.writeValue(new File(CAR_JSON_FILE_PATH), cars);
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении в JSON файл: " + e.getMessage());
            return false;
        }
    }

}
