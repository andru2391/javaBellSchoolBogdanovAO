package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.model.Client;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepositoryJpa extends JpaRepository<Client, Integer> {

    // Найти по номеру паспорта
    Optional<Client> findByPassportNumber(String passportNumber);

    // Комбинированный поиск (аналог findByExactMatch)
    List<Client> findByFullNameContainingOrPassportNumberContainingOrTelephoneNumberContaining(
            String fullName, String passportNumber, String telephoneNumber);

    // Проверка существования по паспорту
    boolean existsByPassportNumber(String passportNumber);
}