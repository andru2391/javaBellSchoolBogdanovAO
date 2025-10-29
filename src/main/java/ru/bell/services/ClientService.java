package ru.bell.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Client;
import ru.bell.repositories.ClientRepositoryJpa;
import ru.bell.services.kafka.KafkaSender;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepositoryJpa clientRepository;
    private final KafkaSender kafkaSender;

    public ClientService(ClientRepositoryJpa clientRepository, KafkaSender kafkaSender) {
        this.clientRepository = clientRepository;
        this.kafkaSender = kafkaSender;
    }



    public void addClient(Client client) {
        if (!isValidPassport(client.getPassportNumber())) {
            throw new IllegalArgumentException("Невалидный номер паспорта: " + client.getPassportNumber());
        }

        kafkaSender.sendClientMessage(client);
    }



    public Client findClientByPassport(String passportNumber) {
        return clientRepository.findByPassportNumber(passportNumber).orElse(null);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public List<Client> searchClients(String searchTerm) {
        return clientRepository.findByFullNameContainingOrPassportNumberContainingOrTelephoneNumberContaining(
                searchTerm, searchTerm, searchTerm);
    }

    public boolean isPassportUnique(String passportNumber) {
        return !clientRepository.existsByPassportNumber(passportNumber);
    }


    public Client findClientById(Integer id) {
        return clientRepository.findById(id).orElse(null);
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
