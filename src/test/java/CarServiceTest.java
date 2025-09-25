import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;
import ru.bell.repositories.CarRepository;
import ru.bell.services.CarService;

import java.math.BigDecimal;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CarServiceTest extends BaseTest{

    private CarRepository carRepository;
    private CarService carService;

    @BeforeEach
    void setUp() {
        carRepository = mock(CarRepository.class);
        carService = new CarService(carRepository);
    }

    @Test
    void addCar_WithInvalidVIN_ShouldNotCallRepository() {
        Car car = new Car("INVALID", "Toyota", "Camry", 2020, BigDecimal.ONE, CarStatus.AVAILABLE);

        carService.addCar(car);

        verify(carRepository, never()).addCar(any()); // репозиторий не должен вызываться
    }

    @Test
    void addCar_WithDuplicateVIN_ShouldNotAddCar() {
        Car car = new Car("VALIDVIN123456789", "Toyota", "Camry", 2020, BigDecimal.ONE, CarStatus.AVAILABLE);
        when(carRepository.isVINUnique("VALIDVIN123456789")).thenReturn(false);

       carService.addCar(car);

        verify(carRepository, never()).addCar(car); // Не добавляем дубликат
    }

    @Test
    void isValidVIN_WithValidVIN_ShouldReturnTrue() {
        assertTrue(CarService.isValidVIN("1HGCM82633A123456"));
        assertTrue(CarService.isValidVIN("1HG-CM82633A123456")); // с дефисами
    }

    @Test
    void isValidVIN_WithInvalidVIN_ShouldReturnFalse() {
        assertFalse(CarService.isValidVIN("1HGCM82633A12345")); // слишком короткий
        assertFalse(CarService.isValidVIN("1HGCM82633A1234567")); // слишком длинный
        assertFalse(CarService.isValidVIN("1HGCM82633A12345O")); // буква O вместо 0
    }
}