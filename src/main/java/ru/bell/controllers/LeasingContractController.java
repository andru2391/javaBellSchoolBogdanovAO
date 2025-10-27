package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.request.LeasingContractRequest;
import ru.bell.dto.response.LeasingContractResponse;
import ru.bell.model.LeasingContract;
import ru.bell.services.LeasingContractService;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public ResponseEntity<Map<String, String>> createContract(@Valid @RequestBody LeasingContractRequest request) {
        logger.info("POST /api/contracts - создание договора. Клиент: {}, Авто: {}",
                request.getClientPassport(), request.getCarVin());

        leasingContractService.createLeasingContract(
                request.getClientPassport(),
                request.getCarVin(),
                request.getInitialPayment(),
                request.getContractDuration(),
                request.getInterestRate()
        );

        return ResponseEntity.accepted()
                .body(Map.of(
                        "status", "принято в обработку",
                        "message", "Договор поставлен в очередь на создание"
                ));
    }

    // GET /api/contracts/active - активные договоры
    @GetMapping("/active")
    public List<LeasingContractResponse> getActiveContracts() {
        logger.info("GET /api/contracts/active - получение активных договоров");
        return leasingContractService.getActiveLeasingContracts().stream()
                .map(LeasingContractResponse::new)
                .collect(Collectors.toList());
    }

    // GET /api/contracts/client/{clientId} - история договоров клиента
    @GetMapping("/client/{clientId}")
    public List<LeasingContractResponse> getClientContracts(@PathVariable Integer clientId) {
        logger.info("GET /api/contracts/client/{} - история договоров клиента", clientId);
        return leasingContractService.getClientLeasingContracts(clientId).stream()
                .map(LeasingContractResponse::new)
                .collect(Collectors.toList());
    }

    // PATCH /api/contracts/{number}/close - закрыть договор
    @PatchMapping("/{number}/close")
    public LeasingContractResponse closeContract(@PathVariable("number") String contractNumber) {
        logger.info("PATCH /api/contracts/{}/close - закрытие договора", contractNumber);
        LeasingContract contract = leasingContractService.closeLeasingContract(contractNumber);
        return new LeasingContractResponse(contract);
    }


}