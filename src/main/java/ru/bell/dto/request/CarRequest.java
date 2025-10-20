package ru.bell.dto.request;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CarRequest {
    @NotBlank(message = "VIN обязателен")
    @Size(min = 17, max = 17, message = "VIN должен содержать 17 символов")
    private String vin;

    @NotBlank(message = "Марка обязательна")
    @Size(max = 50, message = "Марка не более 50 символов")
    private String brand;

    @NotBlank(message = "Модель обязательна")
    @Size(max = 50, message = "Модель не более 50 символов")
    private String model;

    @Min(value = 2000, message = "Год выпуска должен быть после 2000")
    @Max(value = 2025, message = "Год выпуска должен быть до 2025")
    private int yearOfManufacture;

    @NotNull(message = "Цена обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть положительной")
    private BigDecimal price;


    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYearOfManufacture() {
        return yearOfManufacture;
    }

    public void setYearOfManufacture(int yearOfManufacture) {
        this.yearOfManufacture = yearOfManufacture;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
