package ru.bell.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.entities.Car;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class CarService {
    private static final String CAR_JSON_FILE_PATH = "cars.json";
    private CopyOnWriteArrayList<Car> cars;
    private final ObjectMapper objectMapper;

    // Флаг для отслеживания загрузки
    private volatile boolean isLoading = false;
    // Executor для фоновой загрузки
    private final ExecutorService executor;


    public CarService(ExecutorService sharedExecutor) {
        this.executor = sharedExecutor;
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        loadCarsFromJsonFileAsync();
    }




    private void loadCarsFromJsonFileAsync() {
        isLoading = true;

        executor.execute(() -> {
            try {
                System.out.println("Загрузка данных автомобилей начата в потоке: " +
                        Thread.currentThread().getName());

                File file = new File(CAR_JSON_FILE_PATH);
                if (!file.exists() || file.length() == 0) {
                    cars = new CopyOnWriteArrayList<>();
                    System.out.println("Файл не существует или пуст.");
                    isLoading = false;
                    return;
                }

                Car[] carsArray = objectMapper.readValue(file, Car[].class);
                if (carsArray != null) {
                    cars = new CopyOnWriteArrayList<>(Arrays.asList(carsArray));
                    System.out.println("Данные загружены! Автомобилей: " + cars.size());
                } else {
                    cars = new CopyOnWriteArrayList<>();
                }

            } catch (IOException e) {
                System.out.println("Ошибка при чтении JSON файла: " + e.getMessage());
                cars = new CopyOnWriteArrayList<>();
            } finally {
                isLoading = false;
            }
        });
    }

    public boolean getLoadStatus(){
        return isLoading;
    }


    private boolean isLoading() {
        if (isLoading) {
            System.out.println("Данные автомобилей еще загружаются, пожалуйста, подождите...");
            return true;
        }
        return false;
    }


    public boolean addCar(Car newCar) {
        if (isLoading()) {
            return false;
        }

        // Проверяем валидность VIN перед добавлением
        if(!isValidVIN(newCar.getVINNumber())){
            System.out.println("Не удалось добавить машину, VIN не валиден");
            return false;
        }

        // Проверяем уникальность VIN перед добавлением
        if (!isVINUnique(newCar.getVINNumber())) {
            System.out.println("Не удалось добавить машшину, VIN не уникален");
            return false;
        }
        cars.add(newCar);

        try {
            boolean saveResult = saveCarsToJsonFileAsync().get();
            if (saveResult){
                System.out.println("Машина добавлена успешно!");
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Car> getAllCars() {
        if (isLoading()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(cars);
    }

    public void displayAllCars(){
        if (isLoading()) {
            return;
        }

        if (cars.isEmpty()) {
            System.out.println("Список машин пуст");
            return;
        }

        System.out.println("=== СПИСОК МАШИН ===");
        for (int i = 0; i < cars.size(); i++) {
            Car car = cars.get(i);
            System.out.printf("%d. [VIN: %s] %s %s, %d г. - %s р. (%s)%n",
                    i + 1,
                    car.getVINNumber(),
                    car.getBrand(),
                    car.getModel(),
                    car.getYearOfManufacture(),
                    car.getPrice().toString(),
                    car.getStatus().name());
        }
    }

    public List<Car> findCarsByCriteria(String brandFilter, String modelFilter, Integer yearFilter) {
        if (isLoading()) {
            return new ArrayList<>();
        }
        List<Car> result = cars.stream()
                .filter(car -> (car.getBrand().equalsIgnoreCase(brandFilter)))
                .filter(car -> (car.getModel().equalsIgnoreCase(modelFilter)))
                .filter(car -> (car.getYearOfManufacture() == yearFilter))
                .collect(Collectors.toList());

        return result.isEmpty() ? new ArrayList<>() : result;
    }


    public Car findCarByVin(String vin) {
        if (isLoading()) {
            return null;
        }
        return cars.stream()
                .filter(car -> car.getVINNumber().equalsIgnoreCase(vin))
                .findFirst()
                .orElse(null);
    }


    private boolean isVINUnique(String vin) {
        return cars.stream().noneMatch(car -> car.getVINNumber().equalsIgnoreCase(vin));
    }

    private static boolean isValidVIN(String vin) {
        String cleaned = vin.replaceAll("[\\s-]", "");
        String VINRegex = "[A-HJ-NPR-Z0-9]{17}";
        return cleaned.matches(VINRegex);
    }


    private void loadCarsFromJsonFile() {
        File file = new File(CAR_JSON_FILE_PATH);

        if (!file.exists() || file.length() == 0) {
            cars = new CopyOnWriteArrayList<>();
            return;
        }

        try {
            Car[] carsArray = objectMapper.readValue(file, Car[].class);
            if (carsArray != null) {
                cars = new CopyOnWriteArrayList<>(Arrays.asList(carsArray));
            } else {
                cars = new CopyOnWriteArrayList<>();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении JSON файла: " + e.getMessage());
            cars = new CopyOnWriteArrayList<>();
        }
    }

    public Future<Boolean> saveCarsToJsonFileAsync() {
        return executor.submit(() -> {
            try {
                objectMapper.writeValue(new File(CAR_JSON_FILE_PATH), cars);
                return true;
            } catch (IOException e) {
                System.out.println("Ошибка при сохранении в JSON файл: " + e.getMessage());
                return false;
            }
        });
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

