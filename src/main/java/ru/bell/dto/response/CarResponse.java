package ru.bell.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import ru.bell.model.Car;
import ru.bell.model.enums.CarStatus;

import java.math.BigDecimal;
import java.util.Objects;

public class CarResponse {
    @JsonProperty("vinnumber")
    private String vin;
    private String brand;
    private String model;
    private int yearOfManufacture;
    private BigDecimal price;
    private CarStatus status;

    public CarResponse() {
    }

    public CarResponse(Car car) {
        this.vin = car.getVINNumber();
        this.brand = car.getBrand();
        this.model = car.getModel();
        this.yearOfManufacture = car.getYearOfManufacture();
        this.price = car.getPrice();
        this.status = car.getStatus();
    }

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

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarResponse that)) return false;
        return yearOfManufacture == that.yearOfManufacture && Objects.equals(vin, that.vin) && Objects.equals(brand, that.brand) && Objects.equals(model, that.model) && Objects.equals(price, that.price) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vin, brand, model, yearOfManufacture, price, status);
    }
}
