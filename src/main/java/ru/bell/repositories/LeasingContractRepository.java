package ru.bell.repositories;

import ru.bell.model.LeasingContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.utils.LogUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LeasingContractRepository {
    private static final String CONTRACTS_JSON_FILE = "data/contracts.json";
    private List<LeasingContract> contracts;
    private final ObjectMapper objectMapper;

    public LeasingContractRepository() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.contracts = loadContractsFromJsonFile();
    }

    // Добавить договор
    public boolean addContract(LeasingContract contract) {
        contracts.add(contract);
        return saveContractsToJsonFile();
    }

    // Получить все договоры
    public List<LeasingContract> getAllContracts() {
        return new ArrayList<>(contracts);
    }

    // Получить активные договоры
    public List<LeasingContract> getActiveContracts() {
        return contracts.stream()
                .filter(contract -> contract.getContractStatus() == ru.bell.model.enums.ContractStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    // Найти договор по номеру
    public LeasingContract getContractByNumber(String contractNumber) {
        return contracts.stream()
                .filter(contract -> contract.getContractNumber().equals(contractNumber))
                .findFirst()
                .orElse(null);
    }

    // Найти договоры клиента по паспорту
    public List<LeasingContract> getClientContracts(String clientPassport) {
        return contracts.stream()
                .filter(contract -> contract.getClient().getPassportNumber().equals(clientPassport))
                .collect(Collectors.toList());
    }

    // Найти следующий номер договора
    public int findNextContractNumber() {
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
                // Пропускаем некорректные номера
            }
        }

        return maxNumber + 1;
    }

    // Сохранение данных
    public boolean saveContractsToJsonFile() {
        try {
            objectMapper.writeValue(new File(CONTRACTS_JSON_FILE), contracts);
            return true;
        } catch (IOException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при сохранении договоров: {}", e.getMessage());
            System.out.println("Ошибка при сохранении договоров: " + e.getMessage());
            return false;
        }
    }

    // Загрузка данных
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
            LogUtil.ERROR_LOGGER.error("Ошибка при загрузке договоров: {}", e.getMessage());
            System.out.println("Ошибка при загрузке договоров: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}