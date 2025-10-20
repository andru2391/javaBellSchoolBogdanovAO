package ru.bell.services.sync;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ContractSyncRunner implements ApplicationRunner {
    private final ContractSyncService contractSyncService;

    public ContractSyncRunner(ContractSyncService contractSyncService) {
        this.contractSyncService = contractSyncService;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("Contract Sync Runner started");
        contractSyncService.syncContracts();
    }
}
