package ru.bell.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class PaymentRequest {
    @NotBlank(message = "Номер договора обязателен")
    private String contractNumber;

    @NotNull(message = "Номер платежа обязателен")
    @Min(value = 1, message = "Номер платежа должен быть положительным")
    private Integer paymentNumber;

    @NotNull(message = "Сумма платежа обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Сумма платежа должна быть положительной")
    private BigDecimal amount;

    // Геттеры и сеттеры
    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }

    public Integer getPaymentNumber() { return paymentNumber; }
    public void setPaymentNumber(Integer paymentNumber) { this.paymentNumber = paymentNumber; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
