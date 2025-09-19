package ru.bell.services;

import ru.bell.entities.LeasingContract;
import ru.bell.entities.Payment;
import ru.bell.entities.enums.ContractStatus;
import ru.bell.entities.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;

public class PaymentService {
    private final LeasingContractService contractService;
    private final ExecutorService executor;

    public PaymentService(LeasingContractService contractService, ExecutorService sharedExecutor) {
        this.executor = sharedExecutor;
        this.contractService = contractService;
    }

    // Регистрация платежа
    public void registerPayment(String contractNumber, int paymentNumber, BigDecimal paidAmount) {
        LeasingContract contract = contractService.getContractByNumber(contractNumber);
        if (contract == null) {
            System.out.println("Договор не найден!");
            return;
        }

        Payment payment = contract.getPayment(paymentNumber);
        if (payment == null) {
            System.out.println("Платеж с таким номером не найден!");
            return;
        }


        if (payment.getStatus() == PaymentStatus.PAID) {
            System.out.println("Этот платеж уже оплачен!");
            return;
        }

        executor.execute(() -> {
            // Система проверяет соответствие суммы
            if (!contract.isPaymentAmountValid(paymentNumber, paidAmount)) {
                System.out.println("Ошибка: Сумма платежа не соответствует требуемой!");
                System.out.println("Требуется: " + payment.getPaymentSum() + " ₽");
                System.out.println("Оплачено: " + paidAmount + " ₽");
                return;
            }

            // Обновляем статус платежа
            payment.setStatus(PaymentStatus.PAID);
            System.out.println("Платеж успешно зарегистрирован!");

            // Проверяем, все ли платежи оплачены
            checkIfContractCompleted(contract);

            return;
        });
    }

    // Метод для получения информации о платежах
    public void displayPendingPayments(String contractNumber) {
        LeasingContract contract = contractService.getContractByNumber(contractNumber);
        if (contract == null) {
            System.out.println("Договор не найден!");
            return;
        }

        System.out.println("\nПредстоящие платежи по договору " + contractNumber + ":");
        boolean hasPendingPayments = false;
        for (Payment payment : contract.getPaymentSchedule()) {
            if (payment.getStatus() == PaymentStatus.NOT_PAID) {
                System.out.printf("Платеж %d: %s ₽%n",
                        payment.getPaymentNumber(),
                        payment.getPaymentSum());
                hasPendingPayments = true;
            }
        }

        if (!hasPendingPayments) {
            System.out.println("Все платежи уже оплачены!");
        }
    }


    private void checkIfContractCompleted(LeasingContract contract) {
        boolean allPaymentsPaid = contract.getPaymentSchedule().stream()
                .allMatch(p -> p.getStatus() == PaymentStatus.PAID);

        if (allPaymentsPaid) {
            contract.setContractStatus(ContractStatus.COMPLETED);
            System.out.println("Все платежи оплачены! Договор завершен.");
        }
    }
}
