package ru.bell.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;


public class LeasingContractRequest {
    @NotBlank(message = "Паспорт клиента обязателен")
    @Pattern(regexp = "[0-9]{10}", message = "Паспорт должен содержать ровно 10 цифр")
    private String clientPassport;

    @NotBlank(message = "VIN автомобиля обязателен")
    @Size(min = 17, max = 17, message = "VIN должен содержать 17 символов")
    private String carVin;

    @NotNull(message = "Первоначальный взнос обязателен")
    @DecimalMin(value = "0.0", inclusive = false, message = "Взнос должен быть положительным")
    private BigDecimal initialPayment;

    @Min(value = 1, message = "Срок договора должен быть не менее 1 месяца")
    @Max(value = 60, message = "Срок договора не может превышать 60 месяцев")
    private int contractDuration;

    @Min(value = 1, message = "Процентная ставка должна быть не менее 1%")
    private int interestRate;


    public String getClientPassport() {
        return clientPassport;
    }

    public void setClientPassport(String clientPassport) {
        this.clientPassport = clientPassport;
    }

    public String getCarVin() {
        return carVin;
    }

    public void setCarVin(String carVin) {
        this.carVin = carVin;
    }

    public BigDecimal getInitialPayment() {
        return initialPayment;
    }

    public void setInitialPayment(BigDecimal initialPayment) {
        this.initialPayment = initialPayment;
    }

    public int getContractDuration() {
        return contractDuration;
    }

    public void setContractDuration(int contractDuration) {
        this.contractDuration = contractDuration;
    }

    public int getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(int interestRate) {
        this.interestRate = interestRate;
    }
}
