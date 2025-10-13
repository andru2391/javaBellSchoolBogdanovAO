package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.ContractRequest;
import ru.bell.model.LeasingContract;
import ru.bell.services.LeasingContractService;


import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class LeasingContractController {

    private final LeasingContractService leasingContractService;
    private static final Logger logger = LoggerFactory.getLogger(LeasingContractController.class);

    public LeasingContractController(LeasingContractService leasingContractService) {
        this.leasingContractService = leasingContractService;
    }

    // POST /api/contracts - создать договор
    @PostMapping
    public LeasingContract createContract(@Valid @RequestBody ContractRequest request) {
        logger.info("POST /api/contracts - создание договора. Клиент: {}, Авто: {}",
                request.getClientPassport(), request.getCarVin());
        return leasingContractService.createLeasingContract(
                request.getClientPassport(),
                request.getCarVin(),
                request.getInitialPayment(),
                request.getContractDuration(),
                request.getInterestRate()
        );
    }

    // GET /api/contracts/active - активные договоры
    @GetMapping("/active")
    public List<LeasingContract> getActiveContracts() {
        logger.info("GET /api/contracts/active - получение активных договоров");
        return leasingContractService.getActiveLeasingContracts();
    }

    // GET /api/contracts/client/{clientId} - история договоров клиента
    @GetMapping("/client/{clientId}")
    public List<LeasingContract> getClientContracts(@PathVariable Integer clientId) {
        logger.info("GET /api/contracts/client/{} - история договоров клиента", clientId);
        return leasingContractService.getClientLeasingContracts(clientId);
    }

    // PATCH /api/contracts/{number}/close - закрыть договор
    @PatchMapping("/{number}/close")
    public LeasingContract closeContract(@PathVariable("number") String contractNumber) {
        logger.info("PATCH /api/contracts/{}/close - закрытие договора", contractNumber);
        return leasingContractService.closeLeasingContract(contractNumber);
    }


}