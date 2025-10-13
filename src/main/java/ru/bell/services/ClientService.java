package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Client;
import ru.bell.repositories.ClientRepositoryJdbc;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepositoryJdbc clientRepository;

    public ClientService(ClientRepositoryJdbc clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client addClient(Client client) {
        if (!isValidPassport(client.getPassportNumber())) {
            throw new IllegalArgumentException("Невалидный номер паспорта: " + client.getPassportNumber());
        }

        if (!isValidPhone(client.getTelephoneNumber())) {
            throw new IllegalArgumentException("Невалидный номер телефона: " + client.getTelephoneNumber());
        }

        if (!isPassportUnique(client.getPassportNumber())) {
            throw new IllegalArgumentException("Паспорт не уникален: " + client.getPassportNumber());
        }

        return clientRepository.save(client);
    }

    public Client findClientByPassport(String passportNumber) {
        return clientRepository.findByPassportNumber(passportNumber);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public List<Client> searchClients(String searchTerm) {
        return clientRepository.findByExactMatch(searchTerm);
    }

    public boolean isPassportUnique(String passportNumber) {
        return !clientRepository.existsByPassportNumber(passportNumber);
    }


    public Client findClientById(Integer id) {
        return clientRepository.findById(id);
    }

    public boolean isValidPassport(String passportNumber) {
        if (passportNumber == null) return false;
        String cleaned = passportNumber.replaceAll("[\\s-]", "");
        return cleaned.matches("[0-9]{10}");
    }

    public boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String cleaned = phone.replaceAll("[\\s()\\-]", "");
        return cleaned.matches("\\+\\d{1}\\d{10}");
    }
}
