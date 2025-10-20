package ru.bell.dto.request;

import jakarta.validation.constraints.*;

public class ClientRequest {
    @NotBlank(message = "Паспорт обязателен")
    @Pattern(regexp = "[0-9]{10}", message = "Паспорт должен содержать 10 цифр")
    private String passportNumber;

    @NotBlank(message = "ФИО обязательно")
    @Size(min = 2, max = 100, message = "ФИО должно быть от 2 до 100 символов")
    private String fullName;

    @NotBlank(message = "Телефон обязателен")
    @Pattern(regexp = "^\\+7\\d{10}$", message = "Телефон должен быть в формате +7XXXXXXXXXX")
    private String telephoneNumber;

    // Геттеры и сеттеры
    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTelephoneNumber() {
        return telephoneNumber;
    }

    public void setTelephoneNumber(String telephoneNumber) {
        this.telephoneNumber = telephoneNumber;
    }
}