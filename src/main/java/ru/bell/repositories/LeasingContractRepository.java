package ru.bell.repositories;

import org.springframework.stereotype.Repository;
import ru.bell.model.LeasingContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.model.enums.ContractStatus;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class LeasingContractRepository {
    private static final String CONTRACTS_JSON_FILE = "data/contracts.json";
    private List<LeasingContract> contracts;
    private final ObjectMapper objectMapper;

    public LeasingContractRepository() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.contracts = loadContractsFromJsonFile();
    }

    public LeasingContract save(LeasingContract leasingContract) {
        contracts.removeIf(c -> c.getContractNumber().equals(leasingContract.getContractNumber()));
        contracts.add(leasingContract);
        saveContractsToJsonFile();
        return leasingContract;
    }

    public List<LeasingContract> findAll() {
        return new ArrayList<>(contracts);
    }

    public Optional<LeasingContract> findById(String contractNumber) {
        return contracts.stream()
                .filter(leasingContract -> leasingContract.getContractNumber().equals(contractNumber))
                .findFirst();
    }

    public List<LeasingContract> findActiveContracts() {
        return contracts.stream()
                .filter(leasingContract -> leasingContract.getContractStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
    }


    public List<LeasingContract> findByClientId(Integer clientId) {
        return contracts.stream()
                .filter(leasingContract -> {
                    Integer contractClientId = leasingContract.getClient().getId();
                    return contractClientId != null && contractClientId.equals(clientId);
                })
                .collect(Collectors.toList());
    }

    public void closeContract(String contractNumber) {
        findById(contractNumber).ifPresent(leasingContract -> {
            leasingContract.setContractStatus(ContractStatus.COMPLETED);
            save(leasingContract);
        });
    }

    private boolean saveContractsToJsonFile() {
        try {
            objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении договоров: " + e.getMessage(), e);
        }
    }

    private List<LeasingContract> loadContractsFromJsonFile() {
        File file = new File(CONTRACTS_JSON_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            LeasingContract[] contractsArray = objectMapper.readValue(file, LeasingContract[].class);
            return new ArrayList<>(List.of(contractsArray));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке договоров: " + e.getMessage(), e);
        }
    }
}