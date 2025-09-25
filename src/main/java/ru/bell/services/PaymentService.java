package ru.bell.services;

import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.ContractStatus;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.LeasingContractRepository;
import ru.bell.repositories.PaymentRepository;
import ru.bell.utils.LogUtil;

import java.math.BigDecimal;
import java.util.List;

public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LeasingContractRepository leasingContractRepository;

    public PaymentService(PaymentRepository paymentRepository, LeasingContractRepository leasingContractRepository) {
        this.paymentRepository = paymentRepository;
        this.leasingContractRepository = leasingContractRepository;
    }

    // Регистрация платежа
    public boolean registerPayment(String contractNumber, int paymentNumber, BigDecimal paidAmount) {
        LeasingContract contract = leasingContractRepository.getContractByNumber(contractNumber);
        if (contract == null) {
            LogUtil.ERROR_LOGGER.error("Договор с номером {} не найден! ", contractNumber);
            System.out.println("Договор не найден!");
            return false;
        }

        // Получаем платеж из репозитория вместо договора
        List<Payment> payments = paymentRepository.getPaymentScheduleByContractNumber(contractNumber);
        Payment payment = findPaymentByNumber(payments, paymentNumber);

        if (payment == null) {
            LogUtil.ERROR_LOGGER.error("Платеж с номером {} не найден! ", paymentNumber);
            System.out.println("Платеж с таким номером не найден!");
            return false;
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            LogUtil.ERROR_LOGGER.error("Платеж с номером {} уже оплачен! ", paymentNumber);
            System.out.println("Этот платеж уже оплачен!");
            return false;
        }

        // Проверяем соответствие суммы
        if (!isPaymentAmountValid(payment, paidAmount)) {
            LogUtil.ERROR_LOGGER.error("Ошибка: Сумма платежа не соответствует требуемой! Требуется: {} ₽. Оплачено: {} ₽. ", payment.getPaymentSum(), paidAmount);
            System.out.println("Ошибка: Сумма платежа не соответствует требуемой!");
            System.out.println("Требуется: " + payment.getPaymentSum() + " ₽");
            System.out.println("Оплачено: " + paidAmount + " ₽");
            return false;
        }

        // Обновляем статус платежа через репозиторий
        boolean updated = paymentRepository.updatePaymentStatus(contractNumber, paymentNumber, PaymentStatus.PAID);
        if (updated) {
            System.out.println("Платеж успешно зарегистрирован!");

            // Проверяем, все ли платежи оплачены
            checkIfContractCompleted(contract);
            return true;
        } else {
            LogUtil.ERROR_LOGGER.error("Ошибка при обновлении статуса платежа номер {}! ", paymentNumber);
            System.out.println("Ошибка при обновлении статуса платежа!");
            return false;
        }
    }

    // Метод для получения информации о платежах
    public void displayPendingPayments(String contractNumber) {

        if (contractNumber == null) {
            System.out.println("Договор не найден!");
            return;
        }

        // Получаем платежи из репозитория
        List<Payment> payments = paymentRepository.getPaymentScheduleByContractNumber(contractNumber);

        System.out.println("\nПредстоящие платежи по договору " + contractNumber + ":");
        boolean hasPendingPayments = false;

        for (Payment payment : payments) {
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

    // Вспомогательный метод для поиска платежа по номеру
    private Payment findPaymentByNumber(List<Payment> payments, int paymentNumber) {
        for (Payment payment : payments) {
            if (payment.getPaymentNumber() == paymentNumber) {
                return payment;
            }
        }
        return null;
    }

    // Вспомогательный метод для проверки суммы платежа
    private boolean isPaymentAmountValid(Payment payment, BigDecimal paidAmount) {
        return paidAmount != null && paidAmount.compareTo(payment.getPaymentSum()) == 0;
    }

    private void checkIfContractCompleted(LeasingContract contract) {
        // Получаем актуальные данные из репозитория
        List<Payment> payments = paymentRepository.getPaymentScheduleByContractNumber(contract.getContractNumber());

        boolean allPaymentsPaid = payments.stream()
                .allMatch(p -> p.getStatus() == PaymentStatus.PAID);

        if (allPaymentsPaid) {
            contract.setContractStatus(ContractStatus.COMPLETED);
            System.out.println("Все платежи оплачены! Договор завершен.");
        }
    }

    public boolean savePaymentScheduleForContract(LeasingContract contract) {
        if (contract == null) {
            return false;
        }

        String contractNumber = contract.getContractNumber();
        List<Payment> paymentSchedule = contract.getPaymentSchedule();

        if (contractNumber == null || paymentSchedule == null || paymentSchedule.isEmpty()) {
            LogUtil.ERROR_LOGGER.error("Ошибка: Нельзя сохранить пустой график платежей для договора: {}", contractNumber);
            System.out.println("Ошибка: Нельзя сохранить пустой график платежей для договора " + contractNumber);
            return false;
        }

        boolean saved = paymentRepository.savePaymentSchedule(contractNumber, paymentSchedule);
        if (saved) {
            System.out.println("График платежей для договора " + contractNumber + " успешно сохранен");
        } else {
            LogUtil.ERROR_LOGGER.error("Ошибка при сохранении графика платежей для договора: {}", contractNumber);
            System.out.println("Ошибка при сохранении графика платежей для договора: " + contractNumber);
        }
        return saved;
    }

    // Дополнительный метод для отображения полного графика платежей
    public void displayFullPaymentSchedule(String contractNumber) {
        List<Payment> payments = paymentRepository.getPaymentScheduleByContractNumber(contractNumber);

        if (payments.isEmpty()) {
            LogUtil.ERROR_LOGGER.error("График платежей для договора: {} не найден!", contractNumber);
            System.out.println("График платежей для договора " + contractNumber + " не найден!");
            return;
        }

        System.out.println("\nПолный график платежей по договору " + contractNumber + ":");
        for (Payment payment : payments) {
            String statusText = (payment.getStatus() == PaymentStatus.PAID) ? "Оплачен" : "Не оплачен";
            System.out.printf("Платеж %d: %s ₽ [%s]%n",
                    payment.getPaymentNumber(),
                    payment.getPaymentSum(),
                    statusText);
        }
    }
}