package ru.bell.services;

import ru.bell.model.Car;
import ru.bell.model.Client;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.CarStatus;
import ru.bell.model.enums.ContractStatus;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.LeasingContractRepository;
import ru.bell.repositories.PaymentRepository;
import ru.bell.utils.LogUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LeasingContractService {
    private final LeasingContractRepository contractRepository;
    private final CarService carService;
    private final ClientService clientService;
    private final PaymentRepository paymentRepository;
    private int nextContractNumber;

    public LeasingContractService(CarService carService, ClientService clientService,
                                  LeasingContractRepository leasingContractRepository, PaymentRepository paymentRepository) {
        this.carService = carService;
        this.clientService = clientService;
        this.contractRepository = leasingContractRepository;
        this.paymentRepository = paymentRepository; // Для сохранения платежей
    }

    public LeasingContract createContract(String clientPassport, String carVIN,
                                          BigDecimal initialPayment, int contractDuration,
                                          int interestRate) {
        Client client = clientService.findClientByPassport(clientPassport);
        Car car = carService.findCarByVin(carVIN);

        if (client == null) {
            LogUtil.ERROR_LOGGER.error("Клиент не найден: {}", client);
            throw new IllegalArgumentException("Клиент не найден");
        }
        if (car == null) {
            LogUtil.ERROR_LOGGER.error("Автомобиль не найден: {}", car);
            throw new IllegalArgumentException("Автомобиль не найден");
        }
        if (car.getStatus() != CarStatus.AVAILABLE) {
            LogUtil.ERROR_LOGGER.error("Автомобиль недоступен: {}", car.getStatus());
            throw new IllegalArgumentException("Автомобиль недоступен");
        }
        if (initialPayment.compareTo(car.getPrice()) >= 0) {
            LogUtil.ERROR_LOGGER.error("Взнос должен быть меньше стоимости авто. Взнос: {} Стоимость авто: {}", initialPayment, car.getPrice());
            throw new IllegalArgumentException("Взнос должен быть меньше стоимости авто");
        }

        String contractNumber = String.format("%03d", nextContractNumber++);
        LeasingContract contract = new LeasingContract(contractNumber, car, client,
                contractDuration, initialPayment, interestRate, ContractStatus.ACTIVE, new ArrayList<>());

        contract.generatePaymentSchedule();
        paymentRepository.savePaymentSchedule(contract.getContractNumber(), contract.getPaymentSchedule());
        carService.updateCarStatus(car.getVINNumber(), CarStatus.LEASED);

        boolean added = contractRepository.addContract(contract);
        if (added) {
            System.out.println("Договор " + contractNumber + " успешно создан");
        }
        return contract;
    }

    public List<LeasingContract> getActiveContracts() {
        return contractRepository.getActiveContracts();
    }

    public void displayActiveContracts() {
        List<LeasingContract> activeContracts = getActiveContracts();

        if (activeContracts.isEmpty()) {
            System.out.println("Активных договоров нет");
            return;
        }

        System.out.println("=== АКТИВНЫЕ ДОГОВОРЫ ===");
        for (int i = 0; i < activeContracts.size(); i++) {
            LeasingContract contract = activeContracts.get(i);
            System.out.printf("%d. Договор %s: %s - %s %s%n",
                    i + 1, contract.getContractNumber(),
                    contract.getClient().getFullName(),
                    contract.getCar().getBrand(),
                    contract.getCar().getModel());
        }
    }

    public LeasingContract getContractByNumber(String contractNumber) {
        LeasingContract contract = contractRepository.getContractByNumber(contractNumber);
        if (contract == null) {
            LogUtil.ERROR_LOGGER.error("Договор не найден: {}", contractNumber);
            System.out.println("Договор с номером " + contractNumber + " не найден");
        }
        return contract;
    }

    public void displayContractDetails(String contractNumber) {
        LeasingContract contract = getContractByNumber(contractNumber);
        if (contract == null) {
            LogUtil.ERROR_LOGGER.error("Договор не найден: {}", contractNumber);
            System.out.println("Договор не найден");
            return;
        }

        System.out.println("=== ДОГОВОР " + contractNumber + " ===");

        Client client = contract.getClient();
        System.out.println("Клиент: ");
        System.out.println("ФИО: " + client.getFullName());
        System.out.println("Телефон: " + client.getTelephoneNumber());
        System.out.println("Паспорт: " + client.getPassportNumber());

        Car car = contract.getCar();
        System.out.println("Автомобиль: ");
        System.out.println("Марка: " + car.getBrand());
        System.out.println("Модель: " + car.getModel());
        System.out.println("VIN: " + car.getVINNumber());
        System.out.println("Стоимость: " + car.getPrice() + " ₽");

        System.out.println("Взнос: " + contract.getInitialPayment() + " ₽");
        System.out.println("Ставка: " + contract.getInterestRate() + "% годовых");
        System.out.println("Срок: " + contract.getContractDuration() + " мес.");

        System.out.println("Платежи:");
        for (Payment payment : contract.getPaymentSchedule()) {
            String status = payment.getStatus() == PaymentStatus.PAID ? "[оплачен]" : "[не оплачен]";
            System.out.printf("%d. %s ₽ %s%n",
                    payment.getPaymentNumber(),
                    payment.getPaymentSum(),
                    status);
        }

        System.out.println("Статус: " + (contract.getContractStatus() == ContractStatus.ACTIVE ? "активен" : "закрыт"));
    }

    public List<LeasingContract> getClientContracts(String clientPassport) {
        List<LeasingContract> clientContracts = contractRepository.getClientContracts(clientPassport);
        if (clientContracts.isEmpty()) {
            LogUtil.ERROR_LOGGER.error("Договор для клиента с паспортом {} не найдены", clientPassport);
            System.out.println("Договоры для клиента с паспортом " + clientPassport + " не найдены");
        }
        return clientContracts;
    }

    public static void showContracts(List<LeasingContract> contractList) {
        for (LeasingContract contract : contractList) {
            System.out.println(contract);
        }
    }
}