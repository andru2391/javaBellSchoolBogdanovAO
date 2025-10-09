package ru.bell.controllers;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.ContractRequest;
import ru.bell.model.LeasingContract;
import ru.bell.services.LeasingContractService;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class LeasingContractController {

    private final LeasingContractService leasingContractService;

    public LeasingContractController(LeasingContractService leasingContractService) {
        this.leasingContractService = leasingContractService;
    }

    // POST /api/contracts - создать договор
    @PostMapping
    public LeasingContract createContract(@Valid @RequestBody ContractRequest request) {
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
        return leasingContractService.getActiveLeasingContracts();
    }

    // GET /api/contracts/client/{clientId} - история договоров клиента
    @GetMapping("/client/{clientId}")
    public List<LeasingContract> getClientContracts(@PathVariable Integer clientId) {
        return leasingContractService.getClientLeasingContracts(clientId);
    }

    // PATCH /api/contracts/{number}/close - закрыть договор
    @PatchMapping("/{number}/close")
    public LeasingContract closeContract(@PathVariable("number") String contractNumber) {
        return leasingContractService.closeLeasingContract(contractNumber);
    }


}