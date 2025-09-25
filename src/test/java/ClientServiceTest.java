import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InOrder;
import ru.bell.model.Client;
import ru.bell.repositories.ClientRepository;
import ru.bell.services.ClientService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientServiceTest extends BaseTest {

    private ClientRepository clientRepository;
    private ClientService clientService;

    @BeforeEach
    void setUp() {
        // Создаем мок репозитория
        clientRepository = mock(ClientRepository.class);
        clientService = new ClientService(clientRepository);
    }

    @Test
    @DisplayName("При невалидном паспорте репозиторий не вызывается")
    void addClient_WithInvalidPassport_ShouldNotCallRepository() {
        Client client = new Client("12345", "Иванов Иван", "+79123456789"); // короткий паспорт

        clientService.addClient(client);

        verify(clientRepository, never()).isPassportUnique(anyString());
        verify(clientRepository, never()).addClient(any());
    }

    @Test
    @DisplayName("При невалидном телефоне репозиторий не вызывается")
    void addClient_WithInvalidPhone_ShouldNotCallRepository() {
        Client client = new Client("1234567890", "Иванов Иван", "89123456789"); // телефон без +

        clientService.addClient(client);

        verify(clientRepository, never()).isPassportUnique(anyString());
        verify(clientRepository, never()).addClient(any());
    }

    @Test
    @DisplayName("При дубликате паспорта клиент не добавляется")
    void addClient_WithDuplicatePassport_ShouldNotAddClient() {
        Client client = new Client("1234567890", "Иванов Иван", "+79123456789");
        when(clientRepository.isPassportUnique("1234567890")).thenReturn(false);

        clientService.addClient(client);

        verify(clientRepository).isPassportUnique("1234567890"); // проверка уникальности вызвана
        verify(clientRepository, never()).addClient(client);    // но добавления нет
    }

    @Test
    @DisplayName("При null клиенте выбрасывается исключение")
    void addClient_WithNullClient_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> clientService.addClient(null));
        verifyNoInteractions(clientRepository); // репозиторий не трогаем
    }

    // Единственный осмысленный тест с добавлением:
    @Test
    @DisplayName("При валидных данных вызывается и проверка уникальности и добавление")
    void addClient_WithValidData_ShouldCallBothRepositoryMethods() {
        Client client = new Client("1234567890", "Иванов Иван", "+79123456789");
        when(clientRepository.isPassportUnique("1234567890")).thenReturn(true);

        clientService.addClient(client);

        // Проверяем ПОРЯДОК и ФАКТ вызовов:
        InOrder inOrder = inOrder(clientRepository);
        inOrder.verify(clientRepository).isPassportUnique("1234567890"); // сначала проверка
        inOrder.verify(clientRepository).addClient(client);              // потом добавление
    }

    @Test
    @DisplayName("Валидация паспорта - корректный формат")
    void isValidPassport_WithValidFormat_ShouldReturnTrue() {
        boolean result = clientService.isValidPassport("1234567890");
        assertTrue(result);
    }

    @Test
    @DisplayName("Валидация паспорта - некорректный формат")
    void isValidPassport_WithInvalidFormat_ShouldReturnFalse() {
        assertFalse(clientService.isValidPassport("12345")); // слишком короткий
        assertFalse(clientService.isValidPassport("12345678901")); // слишком длинный
        assertFalse(clientService.isValidPassport("abcdefghij")); // буквы вместо цифр
        assertFalse(clientService.isValidPassport(null)); // null
    }

    @Test
    @DisplayName("Валидация телефона - корректный формат")
    void isValidPhone_WithValidFormat_ShouldReturnTrue() {
        assertTrue(clientService.isValidPhone("+79123456789"));
        assertTrue(clientService.isValidPhone("+71234567890"));
    }

    @Test
    @DisplayName("Валидация телефона - некорректный формат")
    void isValidPhone_WithInvalidFormat_ShouldReturnFalse() {
        assertFalse(clientService.isValidPhone("89123456789")); // нет +
        assertFalse(clientService.isValidPhone("+791234567")); // слишком короткий
        assertFalse(clientService.isValidPhone("+791234567890")); // слишком длинный
        assertFalse(clientService.isValidPhone("+7abc456789")); // буквы вместо цифр
        assertFalse(clientService.isValidPhone(null)); // null
    }
}
