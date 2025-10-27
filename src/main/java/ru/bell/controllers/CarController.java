package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.request.CarRequest;
import ru.bell.dto.response.CarResponse;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.services.CarService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;
    private static final Logger logger = LoggerFactory.getLogger(CarController.class);


    public CarController(CarService carService) {
        this.carService = carService;
    }

    // POST /api/cars - добавить автомобиль
    @PostMapping
    public ResponseEntity<Map<String, String>> addCar(@Valid @RequestBody CarRequest request) {
        logger.info("POST /api/cars - создание автомобиля: {}", request.getVin());

        Car car = new Car(
                request.getVin(),
                request.getBrand(),
                request.getModel(),
                request.getYearOfManufacture(),
                request.getPrice(),
                CarStatus.AVAILABLE
        );

        carService.addCar(car);

        return ResponseEntity.accepted()
                .body(Map.of(
                        "status", "принято в обработку",
                        "message", "Автомобиль поставлен в очередь на создание"
                ));
    }


    // GET /api/cars - список всех автомобилей
    @GetMapping
    public List<CarResponse> getAllCars() {
        logger.info("GET /api/cars - Получение всех автомобилей");
        return carService.getAllCars().stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    // GET /api/cars/search - поиск по критериям
    @GetMapping("/search")
    public List<CarResponse> searchCars(
            @RequestParam String brand,
            @RequestParam String model,
            @RequestParam int year) {
        logger.info("GET /api/cars/search - Поиск автомобилей по критериям {} - {} - {}", brand, model, year);
        return carService.findCarsByCriteria(brand, model, year).stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    // GET /api/cars/available - доступные авто
    @GetMapping("/available")
    public List<CarResponse> getAvailableCars() {
        logger.info("GET /api/cars/available - Получение всех доступных автомобилей");
        return carService.findAvailableCars().stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }
}