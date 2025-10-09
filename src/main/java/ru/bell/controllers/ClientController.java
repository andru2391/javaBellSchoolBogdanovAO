package ru.bell.controllers;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.ClientRequest;
import ru.bell.model.Client;
import ru.bell.services.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // POST /api/clients - добавить клиента
    @PostMapping
    public Client addClient(@Valid @RequestBody ClientRequest request) {
        // Преобразуем DTO в Entity
        Client client = new Client(
                request.getPassportNumber(),
                request.getFullName(),
                request.getTelephoneNumber()
        );
        return clientService.addClient(client);
    }

    // GET /api/clients - список клиентов
    @GetMapping
    public List<Client> getAllClients() {
        return clientService.getAllClients();
    }

    // GET /api/clients/search - поиск по ФИО/паспорту/телефону
    @GetMapping("/search")
    public List<Client> searchClients(@RequestParam String value) {
        return clientService.searchClients(value);
    }
}