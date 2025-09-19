package ru.bell.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.entities.Car;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CarService {
    private static final String CAR_JSON_FILE_PATH = "cars.json";
    private List<Car> cars;
    private final ObjectMapper objectMapper;

    public CarService() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        loadCarsFromJsonFile();
    }


    public boolean addCar(Car newCar) {
        // Проверяем валидность VIN перед добавлением
        if(!isValidVIN(newCar.getVINNumber())){

            return false;
        }

        // Проверяем уникальность VIN перед добавлением
        if (!isVINUnique(newCar.getVINNumber())) {
            System.out.println("Не удалось добавить машшину, VIN не уникален");
            return false;
        }

        cars.add(newCar);
        return saveCarsToJsonFile(); // Возвращаем true, если запись в файл прошла успешно
    }

    public List<Car> getAllCars() {
        return new ArrayList<>(cars);
    }

    public static void showCars(List<Car> cars){
        for(Car car : cars){
            System.out.println(car);
        }
    }

    public List<Car> findCarsByCriteria(String brandFilter, String modelFilter, Integer yearFilter) {
        List<Car> result = cars.stream()
                .filter(car -> (car.getBrand().equalsIgnoreCase(brandFilter)))
                .filter(car -> (car.getModel().equalsIgnoreCase(modelFilter)))
                .filter(car -> (car.getYearOfManufacture() == yearFilter))
                .collect(Collectors.toList());

        return result.isEmpty() ? null : result;
    }


    public Car findCarByVin(String vin) {
        return cars.stream()
                .filter(car -> car.getVINNumber().equalsIgnoreCase(vin))
                .findFirst()
                .orElse(null);
    }


    public boolean isVINUnique(String vin) {
        boolean isUnique = cars.stream().noneMatch(car -> car.getVINNumber().equalsIgnoreCase(vin));
        if(isUnique) {
            return true;
        }
        System.out.println("Ошибка! VIN не уникален!");
        return false;
    }

    public static boolean isValidVIN(String vin) {
        String cleaned = vin.replaceAll("[\\s-]", "");
        String VINRegex = "[A-HJ-NPR-Z0-9]{17}";
        if(cleaned.matches(VINRegex)) {
            return true;
        }
        System.out.println("VIN не валиден!");
        return false;
    }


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

