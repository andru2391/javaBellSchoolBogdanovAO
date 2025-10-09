package ru.bell.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.bell.model.Client;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Integer> {

    boolean existsByPassportNumber(String passportNumber);

    Client findByPassportNumber(String passportNumber);

    //Комбинированный поиск, по любому параметру
    @Query("SELECT c FROM Client c WHERE " +
            "c.fullName = :searchTerm OR " +
            "c.passportNumber = :searchTerm OR " +
            "c.telephoneNumber = :searchTerm")
    List<Client> findByExactMatch(@Param("searchTerm") String searchTerm);
}
