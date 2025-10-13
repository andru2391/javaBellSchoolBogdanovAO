package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.ClientRequest;
import ru.bell.model.Client;
import ru.bell.services.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // POST /api/clients - добавить клиента
    @PostMapping
    public Client addClient(@Valid @RequestBody ClientRequest request) {
        logger.info("POST /api/clients - создание клиента: {} ({})",
                request.getFullName(), request.getPassportNumber());
        // Преобразуем DTO в Entity
        Client client = new Client(
                request.getPassportNumber(),
                request.getFullName(),
                request.getTelephoneNumber()
        );
        return clientService.addClient(client);
    }

    @GetMapping("/{id}")
    public Client getClientById(@PathVariable Integer id) {
        logger.info("GET /api/clients/{} - поиск клиента по ID", id);
        return clientService.findClientById(id);
    }

    // GET /api/clients - список клиентов
    @GetMapping
    public List<Client> getAllClients() {
        logger.info("GET /api/clients - получение списка всех клиентов");
        return clientService.getAllClients();
    }

    // GET /api/clients/search - поиск по ФИО/паспорту/телефону
    @GetMapping("/search")
    public List<Client> searchClients(@RequestParam String value) {
        logger.info("GET /api/clients/search - поиск клиентов по значению: '{}'", value);
        return clientService.searchClients(value);
    }
}