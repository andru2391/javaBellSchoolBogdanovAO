package ru.bell;

import ru.bell.controllers.CarController;
import ru.bell.controllers.ClientController;
import ru.bell.controllers.LeasingContractController;
import ru.bell.controllers.PaymentController;


import java.util.Scanner;

public class LeasingManager {
    private final CarController carController;
    private final ClientController clientController;
    private final LeasingContractController contractController;
    private final PaymentController paymentController;
    private final Scanner scanner;

    public LeasingManager() {
        this.scanner = new Scanner(System.in);
        this.carController = new CarController(this.scanner);
        this.clientController = new ClientController(this.scanner);
        this.contractController = new LeasingContractController(this.scanner, this.carController, this.clientController);
        this.paymentController = new PaymentController(this.scanner, this.contractController);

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








}

