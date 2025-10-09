package ru.bell.controllers;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.CarRequest;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.services.CarService;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;


    public CarController(CarService carService) {
        this.carService = carService;
    }

    // POST /api/cars - добавить автомобиль
    @PostMapping
    public Car addCar(@Valid @RequestBody CarRequest request) {
        // Преобразуем DTO в Entity
        Car car = new Car(
                request.getVin(),
                request.getBrand(),
                request.getModel(),
                request.getYearOfManufacture(),
                request.getPrice(),
                CarStatus.AVAILABLE  // статус по умолчанию
        );
        return carService.addCar(car);
    }

    // GET /api/cars - список всех автомобилей
    @GetMapping
    public List<Car> getAllCars() {
        return carService.getAllCars();
    }

    // GET /api/cars/search - поиск по критериям
    @GetMapping("/search")
    public List<Car> searchCars(
            @RequestParam String brand,
            @RequestParam String model,
            @RequestParam int year) {
        return carService.findCarsByCriteria(brand, model, year);
    }

    // GET /api/cars/available - доступные авто
    @GetMapping("/available")
    public List<Car> getAvailableCars() {
        return carService.findAvailableCars();
    }
}