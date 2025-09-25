package ru.bell.controllers;

import ru.bell.model.LeasingContract;
import ru.bell.services.LeasingContractService;
import ru.bell.utils.InputLogger;


import java.math.BigDecimal;
import java.util.List;

public class LeasingContractController {
    private final InputLogger scanner;
    private final LeasingContractService contractService;





    public LeasingContractController(InputLogger scanner, LeasingContractService leasingContractService) {
        this.scanner = scanner;
        this.contractService = leasingContractService;

    }

    // ==================== УПРАВЛЕНИЕ ДОГОВОРАМИ ====================
    public void manageContracts() {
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

    public LeasingContractService getContractService() {
        return contractService;
    }
}
