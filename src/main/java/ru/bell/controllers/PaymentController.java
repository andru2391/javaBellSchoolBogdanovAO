package ru.bell.controllers;

import ru.bell.services.LeasingContractService;
import ru.bell.services.PaymentService;
import ru.bell.utils.InputLogger;

import java.math.BigDecimal;
import java.util.Scanner;

public class PaymentController {
    private final InputLogger scanner;
    private final PaymentService paymentService;

    public PaymentController(InputLogger scanner, PaymentService paymentService) {
        this.scanner = scanner;
        this.paymentService = paymentService;
    }


    // ==================== УПРАВЛЕНИЕ ПЛАТЕЖАМИ ====================
    public void managePayments() {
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

    public PaymentService getPaymentService() {
        return paymentService;
    }
}
