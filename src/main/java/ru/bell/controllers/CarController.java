package ru.bell.controllers;

import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.services.CarService;
import ru.bell.utils.InputLogger;

import java.math.BigDecimal;
import java.util.List;

public class CarController {
    private final CarService carService;
    private final InputLogger scanner;



    public CarController(InputLogger scanner, CarService carService) {
        this.carService = carService;
        this.scanner = scanner;
    }

    // ==================== УПРАВЛЕНИЕ АВТОМОБИЛЯМИ ====================
    public void manageCars() {
        while (true) {
            System.out.println("\n=== УПРАВЛЕНИЕ АВТОМОБИЛЯМИ ===");
            System.out.println("1. Добавить автомобиль");
            System.out.println("2. Просмотреть все автомобили");
            System.out.println("3. Найти автомобиль по VIN");
            System.out.println("4. Найти автомобили по марке, модели и году");
            System.out.println("5. Вернуться в главное меню");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addCar();
                    break;
                case "2":
                    displayAllCars();
                    break;
                case "3":
                    findCarByVIN();
                    break;
                case "4":
                    findCarsByCriteria();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void addCar() {
        try {
            System.out.print("VIN номер (17 символов): ");
            String vin = scanner.nextLine();
            if (!carService.isVINUnique(vin)) {
                return;
            }
            if (!CarService.isValidVIN(vin)) {
                return;
            }



            System.out.print("Марка: ");
            String brand = scanner.nextLine();

            System.out.print("Модель: ");
            String model = scanner.nextLine();

            System.out.print("Год выпуска: ");
            int year = Integer.parseInt(scanner.nextLine());

            System.out.print("Стоимость: ");
            BigDecimal price = new BigDecimal(scanner.nextLine());

            Car car = new Car(vin, brand, model, year, price, CarStatus.AVAILABLE);
            if (carService.addCar(car)) {
                System.out.println("Автомобиль добавлен успешно!");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void displayAllCars() {
        carService.showCars();

    }

    private void findCarsByCriteria(){
        System.out.print("Введите марку: ");
        String brand = scanner.nextLine();
        System.out.print("Введите модель: ");
        String model = scanner.nextLine();
        System.out.print("Введите год выпуска: ");
        int year;
        try {
            year = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Введен неправильный год! Попробуйте еще раз!");
            return;
        }
        List<Car> cars = carService.findCarsByCriteria(brand, model, year);
        if (cars != null) {
            System.out.println("Найдены автомобили: " );
            for(Car car : cars){
                System.out.println(car.getBrand() + " " + car.getModel() + " " + car.getYearOfManufacture());
            }
        } else {
            System.out.println("Автомобили не найдены!");
        }
    }

    private void findCarByVIN() {
        System.out.print("Введите VIN: ");
        String vin = scanner.nextLine();
        Car car = carService.findCarByVin(vin);
        if (car != null) {
            System.out.println("Найден автомобиль: " + car.getBrand() + " " + car.getModel());
        } else {
            System.out.println("Автомобиль не найден!");
        }
    }


    public CarService getCarService() {
        return carService;
    }
}
