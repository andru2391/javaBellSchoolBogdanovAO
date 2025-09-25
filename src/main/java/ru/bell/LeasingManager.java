package ru.bell;

import ru.bell.controllers.CarController;
import ru.bell.controllers.ClientController;
import ru.bell.controllers.LeasingContractController;
import ru.bell.controllers.PaymentController;
import ru.bell.database.DatabaseManager;
import ru.bell.repositories.LeasingContractRepository;
import ru.bell.repositories.PaymentRepository;
import ru.bell.services.CarService;
import ru.bell.services.ClientService;
import ru.bell.services.LeasingContractService;
import ru.bell.services.PaymentService;


import java.util.Scanner;

public class LeasingManager {
    private final CarController carController;
    private final ClientController clientController;
    private final LeasingContractController contractController;
    private final PaymentController paymentController;
    private final Scanner scanner;

    public LeasingManager() {
        this.scanner = new Scanner(System.in);

        // Сначала создаем репозитории (они независимы)
        LeasingContractRepository contractRepository = new LeasingContractRepository();
        PaymentRepository paymentRepository = new PaymentRepository();

        // Потом сервисы
        CarService carService = new CarService();
        ClientService clientService = new ClientService();

        // Сервисы получают репозитории, а не другие сервисы
        LeasingContractService contractService = new LeasingContractService(carService, clientService, contractRepository, paymentRepository);
        PaymentService paymentService = new PaymentService(paymentRepository, contractRepository);

        // Контроллеры получают готовые сервисы
        this.carController = new CarController(scanner, carService);
        this.clientController = new ClientController(scanner, clientService);
        this.paymentController = new PaymentController(scanner, paymentService);
        this.contractController = new LeasingContractController(scanner, contractService);
    }

    public void startApplication() {
        System.out.println("=== СИСТЕМА УПРАВЛЕНИЯ ЛИЗИНГОМ ===");

        while (true) {
            showMainMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    carController.manageCars();
                    break;
                case "2":
                    clientController.manageClients();
                    break;
                case "3":
                    contractController.manageContracts();
                    break;
                case "4":
                    paymentController.managePayments();
                    break;
                case "5":
                    System.out.println("Выход из системы...");
                    shutdown();
                    return;
                default:
                    System.out.println("Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private void shutdown() {
        scanner.close();
        DatabaseManager.getInstance().close();
        System.out.println("Приложение завершено корректно");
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


}

