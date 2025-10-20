package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.bell.model.LeasingContract;
import ru.bell.model.enums.ContractStatus;

import java.util.List;

@Repository
public interface LeasingContractRepositoryJpa extends JpaRepository<LeasingContract, String> {

    // Активные договоры
    List<LeasingContract> findByContractStatus(ContractStatus status);

    // Договоры по клиенту
    List<LeasingContract> findByClientId(Integer clientId);

    // Проверка существования договора
    boolean existsByContractNumber(String contractNumber);

    @Query("SELECT DISTINCT lc FROM LeasingContract lc " +
            "LEFT JOIN FETCH lc.paymentSchedule " +
            "LEFT JOIN FETCH lc.car " +
            "LEFT JOIN FETCH lc.client")
    List<LeasingContract> findAllWithDetails();
}