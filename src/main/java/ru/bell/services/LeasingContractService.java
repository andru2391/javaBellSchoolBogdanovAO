package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.response.LeasingContractResponse;
import ru.bell.model.Car;
import ru.bell.model.Client;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.CarStatus;
import ru.bell.model.enums.ContractStatus;
import ru.bell.repositories.LeasingContractRepositoryJpa;
import ru.bell.repositories.LeasingContractRepositoryJson;

import ru.bell.repositories.PaymentRepositoryJpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class LeasingContractService {

    private final LeasingContractRepositoryJpa leasingContractRepositoryJpa;
    private final LeasingContractRepositoryJson leasingContractRepositoryJson;
    private final CarService carService;
    private final ClientService clientService;
    private final PaymentRepositoryJpa paymentRepositoryJpa;
    private final Object numberLock = new Object();

    public LeasingContractService(LeasingContractRepositoryJpa leasingContractRepositoryJpa,
                                  LeasingContractRepositoryJson leasingContractRepositoryJson,
                                  CarService carService,
                                  ClientService clientService,
                                  PaymentRepositoryJpa paymentRepositoryJpa) {
        this.leasingContractRepositoryJpa = leasingContractRepositoryJpa;
        this.leasingContractRepositoryJson = leasingContractRepositoryJson;
        this.carService = carService;
        this.clientService = clientService;
        this.paymentRepositoryJpa = paymentRepositoryJpa;
    }



    public LeasingContract createLeasingContract(String clientPassport, String carVin,
                                                 BigDecimal initialPayment, int contractDuration,
                                                 int interestRate) {
        Client client = clientService.findClientByPassport(clientPassport);
        Car car = carService.findCarByVin(carVin);

        if (client == null) throw new IllegalArgumentException("Клиент не найден");
        if (car == null) throw new IllegalArgumentException("Автомобиль не найден");
        if (car.getStatus() != CarStatus.AVAILABLE) throw new IllegalArgumentException("Автомобиль недоступен");
        if (initialPayment.compareTo(car.getPrice()) >= 0)
            throw new IllegalArgumentException("Взнос должен быть меньше стоимости авто");

        String contractNumber = generateContractNumber();

        LeasingContract leasingContract = new LeasingContract(contractNumber, car, client,
                contractDuration, initialPayment, interestRate, ContractStatus.ACTIVE, new ArrayList<>());

        leasingContract.generatePaymentSchedule();

        // 1. Сохраняем контракт (без платежей)
        LeasingContract savedContract = leasingContractRepositoryJpa.save(leasingContract);

        // 2. Сохраняем платежи (теперь контракт уже есть в БД)
        for (Payment payment : leasingContract.getPaymentSchedule()) {
            paymentRepositoryJpa.save(payment);
        }

        carService.updateCarStatus(car.getVINNumber(), CarStatus.LEASED);

        // 3. Загружаем контракт с платежами
        LeasingContract fullContract = leasingContractRepositoryJpa.findById(savedContract.getContractNumber())
                .orElseThrow(() -> new IllegalStateException("Контракт не найден"));

        // 4. Сохраняем в JSON (преобразуем в DTO только для JSON)
        LeasingContractResponse jsonDto = new LeasingContractResponse(fullContract);
        leasingContractRepositoryJson.save(jsonDto);

        return fullContract;
    }


    public List<LeasingContract> getActiveLeasingContracts() {
        return leasingContractRepositoryJpa.findByContractStatus(ContractStatus.ACTIVE);
    }


    public boolean contractExists(String contractNumber) {
        return leasingContractRepositoryJpa.existsByContractNumber(contractNumber);
    }


    public List<LeasingContract> getClientLeasingContracts(Integer clientId) {
        return leasingContractRepositoryJpa.findByClientId(clientId);
    }


    public LeasingContract closeLeasingContract(String contractNumber) {
        LeasingContract leasingContract = leasingContractRepositoryJpa.findById(contractNumber)
                .orElseThrow(() -> new IllegalArgumentException("Договор не найден"));

        if (leasingContract.getContractStatus() == ContractStatus.COMPLETED) {
            throw new IllegalArgumentException("Договор уже закрыт");
        }
        leasingContract.setContractStatus(ContractStatus.COMPLETED);
        LeasingContract updatedContract = leasingContractRepositoryJpa.save(leasingContract);
        LeasingContractResponse response = new LeasingContractResponse(updatedContract);
        leasingContractRepositoryJson.save(response);

        carService.updateCarStatus(leasingContract.getCar().getVINNumber(), CarStatus.AVAILABLE);

        return updatedContract;
    }


    public LeasingContract getLeasingContractByNumber(String contractNumber) {
        return leasingContractRepositoryJpa.findById(contractNumber)
                .orElseThrow(() -> new IllegalArgumentException("Договор не найден"));
    }


    private String generateContractNumber() {
        synchronized(numberLock) {
            List<LeasingContract> allLeasingContracts = leasingContractRepositoryJpa.findAll();
            int nextNumber = allLeasingContracts.stream()
                    .mapToInt(leasingContract -> {
                        try {
                            return Integer.parseInt(leasingContract.getContractNumber());
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    })
                    .max()
                    .orElse(0) + 1;

            return String.format("%03d", nextNumber);
        }
    }
}