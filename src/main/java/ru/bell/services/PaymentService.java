package ru.bell.services;

import ru.bell.entities.LeasingContract;
import ru.bell.entities.Payment;
import ru.bell.entities.enums.ContractStatus;
import ru.bell.entities.enums.PaymentStatus;

import java.math.BigDecimal;

public class PaymentService {
    private final LeasingContractService contractService;

    public PaymentService(LeasingContractService contractService) {
        this.contractService = contractService;
    }

    // Регистрация платежа
    public boolean registerPayment(String contractNumber, int paymentNumber, BigDecimal paidAmount) {
        LeasingContract contract = contractService.getContractByNumber(contractNumber);
        if (contract == null) {
            System.out.println("Договор не найден!");
            return false;
        }

        Payment payment = contract.getPayment(paymentNumber);
        if (payment == null) {
            System.out.println("Платеж с таким номером не найден!");
            return false;
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            System.out.println("Этот платеж уже оплачен!");
            return false;
        }

        // Система проверяет соответствие суммы
        if (!contract.isPaymentAmountValid(paymentNumber, paidAmount)) {
            System.out.println("Ошибка: Сумма платежа не соответствует требуемой!");
            System.out.println("Требуется: " + payment.getPaymentSum() + " ₽");
            System.out.println("Оплачено: " + paidAmount + " ₽");
            return false;
        }

        // Обновляем статус платежа
        payment.setStatus(PaymentStatus.PAID);
        System.out.println("Платеж успешно зарегистрирован!");

        // Проверяем, все ли платежи оплачены
        checkIfContractCompleted(contract);
        return true;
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
