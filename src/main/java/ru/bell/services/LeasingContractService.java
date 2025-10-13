package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Car;
import ru.bell.model.Client;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.CarStatus;
import ru.bell.model.enums.ContractStatus;
import ru.bell.repositories.LeasingContractRepository;
import ru.bell.repositories.PaymentRepositoryJdbc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeasingContractService {

    private final LeasingContractRepository leasingContractRepository;
    private final CarService carService;
    private final ClientService clientService;
    private final PaymentRepositoryJdbc paymentRepositoryJdbc;

    public LeasingContractService(LeasingContractRepository leasingContractRepository,
                                  CarService carService,
                                  ClientService clientService,
                                  PaymentRepositoryJdbc paymentRepositoryJdbc) {
        this.leasingContractRepository = leasingContractRepository;
        this.carService = carService;
        this.clientService = clientService;
        this.paymentRepositoryJdbc = paymentRepositoryJdbc;
    }


    @Transactional
    public LeasingContract createLeasingContract(String clientPassport, String carVin,
                                                 BigDecimal initialPayment, int contractDuration,
                                                 int interestRate) {
        Client client = clientService.findClientByPassport(clientPassport);
        Car car = carService.findCarByVin(carVin);

        if (client == null) throw new IllegalArgumentException("Клиент не найден");
        if (car == null) throw new IllegalArgumentException("Автомобиль не найден");
        if (car.getStatus() != CarStatus.AVAILABLE) throw new IllegalArgumentException("Автомобиль недоступен");
        if (initialPayment.compareTo(car.getPrice()) >= 0) throw new IllegalArgumentException("Взнос должен быть меньше стоимости авто");

        String contractNumber = generateContractNumber();

        LeasingContract leasingContract = new LeasingContract(contractNumber, car, client,
                contractDuration, initialPayment, interestRate, ContractStatus.ACTIVE, new ArrayList<>());

        leasingContract.generatePaymentSchedule();
        for (Payment payment : leasingContract.getPaymentSchedule()) {
            Payment newPayment = new Payment(contractNumber, payment.getPaymentNumber(), payment.getPaymentSum());
            paymentRepositoryJdbc.save(newPayment);
        }
        carService.updateCarStatus(car.getVINNumber(), CarStatus.LEASED);

        return leasingContractRepository.save(leasingContract);
    }


    public List<LeasingContract> getActiveLeasingContracts() {
        return leasingContractRepository.findActiveContracts();
    }


    public boolean contractExists(String contractNumber) {
        return leasingContractRepository.findById(contractNumber).isPresent();
    }


    public List<LeasingContract> getClientLeasingContracts(Integer clientId) {
        return leasingContractRepository.findByClientId(clientId);
    }


    public LeasingContract closeLeasingContract(String contractNumber) {
        LeasingContract leasingContract = leasingContractRepository.findById(contractNumber)
                .orElseThrow(() -> new IllegalArgumentException("Договор не найден"));

        if (leasingContract.getContractStatus() == ContractStatus.COMPLETED) {
            throw new IllegalArgumentException("Договор уже закрыт");
        }

        leasingContractRepository.closeContract(contractNumber);
        carService.updateCarStatus(leasingContract.getCar().getVINNumber(), CarStatus.AVAILABLE);

        return leasingContractRepository.findById(contractNumber).get();
    }


    public LeasingContract getLeasingContractByNumber(String contractNumber) {
        return leasingContractRepository.findById(contractNumber)
                .orElseThrow(() -> new IllegalArgumentException("Договор не найден"));
    }


    private String generateContractNumber() {
        List<LeasingContract> allLeasingContracts = leasingContractRepository.findAll();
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