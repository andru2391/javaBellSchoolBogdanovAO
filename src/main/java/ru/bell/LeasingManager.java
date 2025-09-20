package ru.bell;

import ru.bell.entities.Car;
import ru.bell.entities.Client;
import ru.bell.entities.LeasingContract;
import ru.bell.entities.enums.CarStatus;
import ru.bell.services.CarService;
import ru.bell.services.ClientService;
import ru.bell.services.LeasingContractService;
import ru.bell.services.PaymentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class LeasingManager {
    private final CarService carService;
    private final ClientService clientService;
    private final LeasingContractService contractService;
    private final PaymentService paymentService;
    private final Scanner scanner;

    public LeasingManager() {
        this.carService = new CarService();
        this.clientService = new ClientService();
        this.contractService = new LeasingContractService(carService, clientService);
        this.paymentService = new PaymentService(contractService);
        this.scanner = new Scanner(System.in);
    }

    public void startApplication() {
        System.out.println("=== СИСТЕМА УПРАВЛЕНИЯ ЛИЗИНГОМ ===");

        while (true) {
            showMainMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    manageCars();
                    break;
                case "2":
                    manageClients();
                    break;
                case "3":
                    manageContracts();
                    break;
                case "4":
                    managePayments();
                    break;
                case "5":
                    System.out.println("Выход из системы...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Управление автомобилями");
        System.out.println("2. Управление клиентами");
        System.out.println("3. Управление договорами");
        System.out.println("4. Управление платежами");
        System.out.println("5. Выход");
        System.out.print("Выберите действие: ");
    }

    // ==================== УПРАВЛЕНИЕ АВТОМОБИЛЯМИ ====================
    private void manageCars() {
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
        CarService.showCars(carService.getAllCars());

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

    // ==================== УПРАВЛЕНИЕ КЛИЕНТАМИ ====================
    private void manageClients() {
        while (true) {
            System.out.println("\n=== УПРАВЛЕНИЕ КЛИЕНТАМИ ===");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Просмотреть всех клиентов");
            System.out.println("3. Найти клиента по паспорту");
            System.out.println("4. Найти клиента по ФИО");
            System.out.println("5. Вернуться в главное меню");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addClient();
                    break;
                case "2":
                    displayAllClients();
                    break;
                case "3":
                    findClientByPassport();
                    break;
                case "4":
                    findClientByName();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void addClient() {
        try {
            System.out.print("Номер паспорта (10 цифр): ");
            String passport = scanner.nextLine();
            if(!clientService.isValidPassport(passport) ||  !clientService.isPassportUnique(passport)){
                return;
            }

            System.out.print("ФИО: ");
            String fullName = scanner.nextLine();

            System.out.print("Телефон (+7...): ");
            String phone = scanner.nextLine();
            if(!clientService.isValidPhone(phone)){
                return;
            }
            Client client = new Client(passport, fullName, phone);
            if (clientService.addClient(client)) {
                System.out.println("Клиент добавлен успешно!");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void displayAllClients() {
        clientService.displayAllClients();
    }

    private void findClientByPassport() {
        System.out.print("Введите номер паспорта: ");
        String passport = scanner.nextLine();
        Client client = clientService.findClientByPassport(passport);
        if (client != null) {
            System.out.println("Найден клиент: " + client.getFullName());
        } else {
            System.out.println("Клиент не найден!");
        }
    }

    private void findClientByName() {
        System.out.print("Введите ФИО для поиска: ");
        String name = scanner.nextLine();
        List<Client> clients = clientService.findClientsByName(name);
        if (clients.isEmpty()) {
            System.out.println("Клиенты не найдены!");
        } else {
            System.out.println("Найдены клиенты:");
            for (Client client : clients) {
                System.out.println("- " + client.getFullName() + " (" + client.getPassportNumber() + ")");
            }
        }
    }

    // ==================== УПРАВЛЕНИЕ ДОГОВОРАМИ ====================
    private void manageContracts() {
        while (true) {
            System.out.println("\n=== УПРАВЛЕНИЕ ДОГОВОРАМИ ===");
            System.out.println("1. Создать договор");
            System.out.println("2. Просмотреть активные договоры");
            System.out.println("3. Посмотреть договор по номеру");
            System.out.println("4. История договоров клиента");
            System.out.println("5. Вернуться в главное меню");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createContract();
                    break;
                case "2":
                    contractService.displayActiveContracts();
                    break;
                case "3":
                    viewContractDetails();
                    break;
                case "4":
                    viewClientContractHistory();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void createContract() {
        try {
            System.out.print("Введите паспорт клиента: ");
            String passport = scanner.nextLine();

            System.out.print("Введите VIN автомобиля: ");
            String vin = scanner.nextLine();

            System.out.print("Введите первоначальный взнос: ");
            BigDecimal initialPayment = new BigDecimal(scanner.nextLine());

            System.out.print("Введите срок договора (мес.): ");
            int duration = Integer.parseInt(scanner.nextLine());

            System.out.print("Введите процентную ставку: ");
            int interestRate = Integer.parseInt(scanner.nextLine());

            LeasingContract contract = contractService.createContract(passport, vin, initialPayment, duration, interestRate);
            System.out.println("Договор создан: " + contract.getContractNumber());
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void viewContractDetails() {
        System.out.print("Введите номер договора: ");
        String contractNumber = scanner.nextLine();
        contractService.displayContractDetails(contractNumber);
    }

    private void viewClientContractHistory() {
        System.out.print("Введите паспорт клиента: ");
        String passport = scanner.nextLine();
        List<LeasingContract> contractList = contractService.getClientContracts(passport);
        LeasingContractService.showContracts(contractList);
    }

    // ==================== УПРАВЛЕНИЕ ПЛАТЕЖАМИ ====================
    private void managePayments() {
        while (true) {
            System.out.println("\n=== УПРАВЛЕНИЕ ПЛАТЕЖАМИ ===");
            System.out.println("1. Зарегистрировать платеж");
            System.out.println("2. Показать выплаты по договору");
            System.out.println("3. Вернуться в главное меню");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    registerPayment();
                    break;
                case "2":
                    showPendingPayments();
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void registerPayment() {
        try {
            System.out.print("Введите номер договора: ");
            String contractNumber = scanner.nextLine();

            System.out.print("Введите номер платежа: ");
            int paymentNumber = Integer.parseInt(scanner.nextLine());

            System.out.print("Введите сумму платежа: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine());

            paymentService.registerPayment(contractNumber, paymentNumber, amount);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showPendingPayments() {
        System.out.print("Введите номер договора: ");
        String contractNumber = scanner.nextLine();
        paymentService.displayPendingPayments(contractNumber);
    }
}

