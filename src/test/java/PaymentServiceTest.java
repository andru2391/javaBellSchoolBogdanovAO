
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import ru.bell.model.LeasingContract;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.repositories.LeasingContractRepository;
import ru.bell.repositories.PaymentRepository;
import ru.bell.services.PaymentService;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.Mockito.*;

class PaymentServiceTest extends BaseTest {

    private PaymentRepository paymentRepository;
    private PaymentService paymentService;
    private LeasingContractRepository leasingContractRepository;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        leasingContractRepository = mock(LeasingContractRepository.class);
        paymentService = new PaymentService(paymentRepository, leasingContractRepository);
    }

    @Test
    @DisplayName("При оплате несуществующего договора платеж не регистрируется")
    void registerPayment_WithNonExistentContract_ShouldNotProcessPayment() {
        // Given
        String contractNumber = "NON_EXISTENT";
        when(leasingContractRepository.getContractByNumber(contractNumber)).thenReturn(null);

        // When
        paymentService.registerPayment(contractNumber, 1, new BigDecimal("10000"));

        // Then
        verify(leasingContractRepository).getContractByNumber(contractNumber);
        verifyNoInteractions(paymentRepository); //С платежами вообще не работаем
    }

    @Test
    @DisplayName("При оплате несуществующего платежа возвращается ошибка")
    void registerPayment_WithNonExistentPayment_ShouldReturnFalse() {
        // Given
        String contractNumber = "001";
        LeasingContract contract = new LeasingContract();
        contract.setContractNumber(contractNumber);

        when(leasingContractRepository.getContractByNumber(contractNumber)).thenReturn(contract);
        when(paymentRepository.getPaymentScheduleByContractNumber(contractNumber))
                .thenReturn(Arrays.asList(new Payment(1, new BigDecimal("10000")))); // Есть только платеж №1

        // When - пытаемся оплатить несуществующий платеж №2
        paymentService.registerPayment(contractNumber, 2, new BigDecimal("10000"));

        // Then
        verify(paymentRepository, never()).updatePaymentStatus(any(), anyInt(), any());
    }

    @Test
    @DisplayName("Повторная оплата уже оплаченного платежа отклоняется")
    void registerPayment_ForAlreadyPaidPayment_ShouldReject() {
        // Given
        String contractNumber = "001";
        LeasingContract contract = new LeasingContract();
        contract.setContractNumber(contractNumber);

        Payment alreadyPaidPayment = new Payment(1, new BigDecimal("10000"));
        alreadyPaidPayment.setStatus(PaymentStatus.PAID); // Уже оплачен

        when(leasingContractRepository.getContractByNumber(contractNumber)).thenReturn(contract);
        when(paymentRepository.getPaymentScheduleByContractNumber(contractNumber))
                .thenReturn(Arrays.asList(alreadyPaidPayment));

        // When
        paymentService.registerPayment(contractNumber, 1, new BigDecimal("10000"));

        // Then
        verify(paymentRepository, never()).updatePaymentStatus(any(), anyInt(), any());
    }

    @Test
    @DisplayName("Оплата с неправильной суммой отклоняется")
    void registerPayment_WithIncorrectAmount_ShouldReject() {
        // Given
        String contractNumber = "001";
        LeasingContract contract = new LeasingContract();
        contract.setContractNumber(contractNumber);

        Payment payment = new Payment(1, new BigDecimal("10000")); // Требуется 10000

        when(leasingContractRepository.getContractByNumber(contractNumber)).thenReturn(contract);
        when(paymentRepository.getPaymentScheduleByContractNumber(contractNumber))
                .thenReturn(Arrays.asList(payment));

        // When - оплачиваем неправильную сумму
        paymentService.registerPayment(contractNumber, 1, new BigDecimal("5000"));

        // Then
        verify(paymentRepository, never()).updatePaymentStatus(any(), anyInt(), any());
    }


}
