package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.request.ClientRequest;
import ru.bell.dto.response.ClientResponse;
import ru.bell.model.Client;
import ru.bell.services.ClientService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // POST /api/clients - добавить клиента
    // POST /api/clients - добавить клиента (асинхронно)
    @PostMapping
    public ResponseEntity<Map<String, String>> addClient(@Valid @RequestBody ClientRequest request) {
        logger.info("POST /api/clients - создание клиента: {} ({})",
                request.getFullName(), request.getPassportNumber());

        Client client = new Client(
                request.getPassportNumber(),
                request.getFullName(),
                request.getTelephoneNumber()
        );

        clientService.addClient(client);

        return ResponseEntity.accepted()
                .body(Map.of(
                        "status", "принято в обработку",
                        "message", "Клиент поставлен в очередь на создание"
                ));
    }

    @GetMapping("/{id}")
    public ClientResponse getClientById(@PathVariable Integer id) {
        logger.info("GET /api/clients/{} - поиск клиента по ID", id);
        Client client = clientService.findClientById(id);
        return new ClientResponse(client);
    }

    // GET /api/clients - список клиентов
    @GetMapping
    public List<ClientResponse> getAllClients() {
        logger.info("GET /api/clients - получение списка всех клиентов");
        return clientService.getAllClients().stream()
                .map(ClientResponse::new)
                .collect(Collectors.toList());
    }

    // GET /api/clients/search - поиск по ФИО/паспорту/телефону
    @GetMapping("/search")
    public List<ClientResponse> searchClients(@RequestParam String value) {
        logger.info("GET /api/clients/search - поиск клиентов по значению: '{}'", value);
        return clientService.searchClients(value).stream()
                .map(ClientResponse::new)
                .collect(Collectors.toList());
    }
}