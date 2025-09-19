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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;


public class LeasingContractService {
    private static final String CONTRACTS_JSON_FILE = "contracts.json";
    private CopyOnWriteArrayList<LeasingContract> contracts;
    private int nextContractNumber = 1;
    private final CarService carService;
    private final ClientService clientService;
    private final ObjectMapper objectMapper;

    // Флаг для отслеживания загрузки
    private volatile boolean isLoading = false;
    // Executor для фоновой загрузки
    private final ExecutorService executor;

    public LeasingContractService(CarService carService, ClientService clientService, ExecutorService sharedExecutor) {
        this.carService = carService;
        this.clientService = clientService;
        this.executor = sharedExecutor;

        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.contracts = new CopyOnWriteArrayList<>();

        waitForDependenciesAndLoad();

    }



    private void loadContractsFromFileAsync() {
        isLoading = true;

        executor.execute(() -> {
            try {
                System.out.println("Загрузка договоров начата в потоке: " +
                        Thread.currentThread().getName());

                File file = new File(CONTRACTS_JSON_FILE);
                if (!file.exists() || file.length() == 0) {
                    contracts = new CopyOnWriteArrayList<>();
                    nextContractNumber = 1; // ← Только если файл пустой!
                    System.out.println("Файл договоров не существует или пуст.");
                    isLoading = false;
                    return;
                }

                LeasingContract[] contractsArray = objectMapper.readValue(file, LeasingContract[].class);
                if (contractsArray != null) {
                    contracts = new CopyOnWriteArrayList<>(Arrays.asList(contractsArray));
                    nextContractNumber = findNextContractNumber(); // ← Вычисляем после загрузки
                    System.out.println("Договоры загружены! Договоров: " + contractsArray.length);
                } else {
                    contracts = new CopyOnWriteArrayList<>();
                    nextContractNumber = 1; // ← Только если массив null
                }

            } catch (IOException e) {
                System.out.println("Ошибка при загрузке договоров: " + e.getMessage());
                contracts = new CopyOnWriteArrayList<>();
                nextContractNumber = 1; // ← При ошибке начинаем с 1
            } finally {
                isLoading = false;
            }
        });
    }

    // Проверка статуса загрузки с выводом сообщения
    public boolean isLoading() {
        if (isLoading) {
            System.out.println("Данные договоров еще загружаются, пожалуйста, подождите...");
            return true;
        }
        return false;
    }



    private void waitForDependenciesAndLoad() {
        executor.execute(() -> {
            try {
                System.out.println("Ожидание загрузки автомобилей и клиентов...");

                // Ждем завершения загрузки автомобилей
                while (carService.getLoadStatus()) {
                    Thread.sleep(100);
                }

                // Ждем завершения загрузки клиентов
                while (clientService.getLoadStatus()) {
                    Thread.sleep(100);
                }
                loadContractsFromFileAsync();
                System.out.println("Зависимые сервисы загружены, начинаю загрузку контрактов...");


            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Прервано ожидание загрузки зависимостей");
            }
        });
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


    private List<LeasingContract> loadContractsFromJsonFile() {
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


    private boolean saveContractsToJsonFile() {
        try {
            objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении договоров: " + e.getMessage());
            return false;
        }
    }

    private Future<Boolean> saveContractsToJsonFileAsync() {
        return executor.submit(() -> {
            try {
                objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
                return true;
            } catch (IOException e) {
                System.out.println("Ошибка при сохранении договоров: " + e.getMessage());
                return false;
            }
        });
    }

    public LeasingContract createContract(String clientPassport, String carVIN,
                                          BigDecimal initialPayment, int contractDuration,
                                          int interestRate) {
        if (isLoading()) {
            return null;
        }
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
        carService.saveCarsToJsonFileAsync();

        contracts.add(contract);
        saveContractsToJsonFileAsync();
        return contract;
    }

    public List<LeasingContract> getActiveContracts() {
        if (isLoading()) {
            return new ArrayList<>();
        }
        return contracts.stream()
                .filter(contract -> contract.getContractStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public void displayActiveContracts() {
        if (isLoading()) {
            return;
        }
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
        if (isLoading()) {
            return null;
        }
        return contracts.stream()
                .filter(contract -> contract.getContractNumber().equals(contractNumber))
                .findFirst()
                .orElse(null);
    }

    public void displayContractDetails(String contractNumber) {
        if (isLoading()) {
            return;
        }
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
        if (isLoading()) {
            return new ArrayList<>();
        }
        return contracts.stream()
                .filter(contract -> contract.getClient().getPassportNumber().equals(clientPassport))
                .collect(Collectors.toList());
    }

    public void showContracts(List<LeasingContract> contractList){
        if (isLoading()) {
            return;
        }
        for (LeasingContract contract : contractList){
            System.out.println(contract);
        }
    }

}