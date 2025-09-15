package ru.bell.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.entities.Car;
import ru.bell.entities.Client;
import ru.bell.entities.LeasingContract;
import ru.bell.entities.Payment;
import ru.bell.entities.enums.CarStatus;
import ru.bell.entities.enums.ContractStatus;
import ru.bell.entities.enums.PaymentStatus;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


public class LeasingContractService {
    private static final String CONTRACTS_JSON_FILE = "contracts.json";
    private List<LeasingContract> contracts;
    private int nextContractNumber = 1;
    private final CarService carService;
    private final ClientService clientService;
    private final ObjectMapper objectMapper;

    public LeasingContractService(CarService carService, ClientService clientService) {
        this.carService = carService;
        this.clientService = clientService;
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.contracts = loadContractsFromFile();
        this.nextContractNumber = findNextContractNumber();
    }

    private List<LeasingContract> loadContractsFromFile() {
        File file = new File(CONTRACTS_JSON_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            LeasingContract[] contractsArray = objectMapper.readValue(file, LeasingContract[].class);
            if (contractsArray != null) {
                return new ArrayList<>(Arrays.asList(contractsArray));
            }
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке договоров: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    private int findNextContractNumber() {
        if (contracts.isEmpty()) {
            return 1;
        }

        int maxNumber = 0;
        for (LeasingContract contract : contracts) {
            try {
                String numberStr = contract.getContractNumber();
                int number = Integer.parseInt(numberStr);
                if (number > maxNumber) {
                    maxNumber = number;
                }
            } catch (NumberFormatException e) {

            }
        }

        return maxNumber + 1;
    }

    private boolean saveContractsToFile() {
        try {
            objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении договоров: " + e.getMessage());
            return false;
        }
    }

    public LeasingContract createContract(String clientPassport, String carVIN,
                                          BigDecimal initialPayment, int contractDuration,
                                          int interestRate) {
        Client client = clientService.findClientByPassport(clientPassport);
        Car car = carService.findCarByVin(carVIN);

        if (client == null) throw new IllegalArgumentException("Клиент не найден");
        if (car == null) throw new IllegalArgumentException("Автомобиль не найден");
        if (car.getStatus() != CarStatus.AVAILABLE) throw new IllegalArgumentException("Автомобиль недоступен");
        if (initialPayment.compareTo(car.getPrice()) >= 0) throw new IllegalArgumentException("Взнос должен быть меньше стоимости авто");

        String contractNumber = String.format("%03d", nextContractNumber++);
        LeasingContract contract = new LeasingContract(contractNumber, car, client,
                contractDuration, initialPayment, interestRate, ContractStatus.ACTIVE, new ArrayList<>());

        contract.generatePaymentSchedule();

        car.setStatus(CarStatus.LEASED);
        carService.saveCarsToJsonFile();

        contracts.add(contract);
        saveContractsToFile();
        return contract;
    }

    public List<LeasingContract> getActiveContracts() {
        return contracts.stream()
                .filter(contract -> contract.getContractStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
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
        return contracts.stream()
                .filter(contract -> contract.getContractNumber().equals(contractNumber))
                .findFirst()
                .orElse(null);
    }

    public void displayContractDetails(String contractNumber) {
        LeasingContract contract = getContractByNumber(contractNumber);
        if (contract == null) {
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
        return contracts.stream()
                .filter(contract -> contract.getClient().getPassportNumber().equals(clientPassport))
                .collect(Collectors.toList());
    }

    public static void showContracts(List<LeasingContract> contractList){
        for (LeasingContract contract : contractList){
            System.out.println(contract);
        }
    }

}