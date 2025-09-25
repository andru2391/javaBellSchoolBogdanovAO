

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseTest {

    @BeforeAll
    public void globalSetup() {
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ ТЕСТОВОЙ СРЕДЫ ===");
        System.out.println("Запуск тестов: " + this.getClass().getSimpleName());
    }
}
