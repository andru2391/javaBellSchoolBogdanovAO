package ru.bell.services.sync;

import org.springframework.stereotype.Service;
import ru.bell.dto.response.LeasingContractResponse;
import ru.bell.model.LeasingContract;
import ru.bell.repositories.LeasingContractRepositoryJpa;
import ru.bell.repositories.LeasingContractRepositoryJson;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContractSyncService {
    private final LeasingContractRepositoryJpa dbRepository;
    private final LeasingContractRepositoryJson jsonRepository;

    public ContractSyncService(LeasingContractRepositoryJpa dbRepository,
                               LeasingContractRepositoryJson jsonRepository) {
        this.dbRepository = dbRepository;
        this.jsonRepository = jsonRepository;
    }

    public void syncContracts() {
        List<LeasingContract> dbContracts = dbRepository.findAllWithDetails();
        List<LeasingContractResponse> jsonContracts = jsonRepository.findAll();

        List<LeasingContractResponse> dbContractDTOs = dbContracts.stream()
                .map(LeasingContractResponse::new)
                .collect(Collectors.toList());

        // Если данные различаются - перезаписываем JSON из БД
        if (!dbContractDTOs.equals(jsonContracts)) {
            jsonRepository.saveAll(dbContractDTOs);  // сохраняем DTO
        }
    }
}
