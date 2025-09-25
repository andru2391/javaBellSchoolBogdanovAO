package ru.bell.controllers;


import ru.bell.model.Client;
import ru.bell.services.ClientService;
import ru.bell.utils.InputLogger;

import java.util.List;


public class ClientController {
    private final ClientService clientService;
    private final InputLogger scanner;

    public ClientController(InputLogger scanner, ClientService clientService) {
        this.clientService = clientService;
        this.scanner = scanner;
    }


    // ==================== УПРАВЛЕНИЕ КЛИЕНТАМИ ====================
    public void manageClients() {
        while (true) {
            System.out.println("\n=== УПРАВЛЕНИЕ КЛИЕНТАМИ ===");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Просмотреть всех клиентов");
            System.out.println("3. Найти клиента по паспорту");
            System.out.println("4. Найти клиента по ФИО");
            System.out.println("5. Вернуться в главное меню");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addClient();
                    break;
                case "2":
                    displayAllClients();
                    break;
                case "3":
                    findClientByPassport();
                    break;
                case "4":
                    findClientByName();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void addClient() {
        try {
            System.out.print("Номер паспорта (10 цифр): ");
            String passport = scanner.nextLine();
            if(!clientService.isValidPassport(passport) ||  !clientService.isPassportUnique(passport)){
                return;
            }

            System.out.print("ФИО: ");
            String fullName = scanner.nextLine();

            System.out.print("Телефон (+7...): ");
            String phone = scanner.nextLine();
            if(!clientService.isValidPhone(phone)){
                return;
            }
            Client client = new Client(passport, fullName, phone);
            if (clientService.addClient(client)) {
                System.out.println("Клиент добавлен успешно!");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void displayAllClients() {
        clientService.displayAllClients();
    }

    private void findClientByPassport() {
        System.out.print("Введите номер паспорта: ");
        String passport = scanner.nextLine();
        Client client = clientService.findClientByPassport(passport);
        if (client != null) {
            System.out.println("Найден клиент: " + client.getFullName());
        } else {
            System.out.println("Клиент не найден!");
        }
    }

    private void findClientByName() {
        System.out.print("Введите ФИО для поиска: ");
        String name = scanner.nextLine();
        List<Client> clients = clientService.findClientsByName(name);
        if (clients.isEmpty()) {
            System.out.println("Клиенты не найдены!");
        } else {
            System.out.println("Найдены клиенты:");
            for (Client client : clients) {
                System.out.println("- " + client.getFullName() + " (" + client.getPassportNumber() + ")");
            }
        }
    }

    public ClientService getClientService() {
        return clientService;
    }
}
