package ru.bell.repositories;

import org.springframework.stereotype.Repository;
import ru.bell.dto.response.LeasingContractResponse;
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
public class LeasingContractRepositoryJson {
    private static final String CONTRACTS_JSON_FILE = "data/contracts.json";
    private List<LeasingContractResponse> contracts;
    private final ObjectMapper objectMapper;

    public LeasingContractRepositoryJson() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.contracts = loadContractsFromJsonFile();
    }

    public LeasingContractResponse save(LeasingContractResponse leasingContractResponse) {
        contracts.removeIf(c -> c.getContractNumber().equals(leasingContractResponse.getContractNumber()));
        contracts.add(leasingContractResponse);
        saveContractsToJsonFile();
        return leasingContractResponse;
    }

    public List<LeasingContractResponse> findAll() {
        return new ArrayList<>(contracts);
    }

    public Optional<LeasingContractResponse> findById(String contractNumber) {
        return contracts.stream()
                .filter(leasingContract -> leasingContract.getContractNumber().equals(contractNumber))
                .findFirst();
    }

    public List<LeasingContractResponse> findActiveContracts() {
        return contracts.stream()
                .filter(leasingContract -> leasingContract.getContractStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public List<LeasingContractResponse> findByClientId(Integer clientId) {
        return contracts.stream()
                .filter(leasingContract -> {
                    Integer contractClientId = leasingContract.getClient().getId();
                    return contractClientId != null && contractClientId.equals(clientId);
                })
                .collect(Collectors.toList());
    }

    public void closeContract(String contractNumber) {
        findById(contractNumber).ifPresent(leasingContractResponse -> {
            leasingContractResponse.setContractStatus(ContractStatus.COMPLETED);
            save(leasingContractResponse);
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

    public boolean saveAll(List<LeasingContractResponse> contracts) {
        try {
            objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении договоров: " + e.getMessage(), e);
        }
    }

    private List<LeasingContractResponse> loadContractsFromJsonFile() {
        File file = new File(CONTRACTS_JSON_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            LeasingContractResponse[] contractsArray = objectMapper.readValue(file, LeasingContractResponse[].class);
            return new ArrayList<>(List.of(contractsArray));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке договоров: " + e.getMessage(), e);
        }
    }
}