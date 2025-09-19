package ru.bell.entities;
//●	Car - автомобиль
//○	Поля: VIN, марка, модель, год выпуска, стоимость, статус (доступен/в лизинге)

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ru.bell.entities.enums.CarStatus;

import java.math.BigDecimal;

public class Car {
    private String VINNumber;
    private String brand;
    private String model;
    private int yearOfManufacture;
    private BigDecimal price;
    private CarStatus status;

    private final Object statusLock = new Object();

    @JsonCreator
    public Car(@JsonProperty("vin") String VINNumber,
               @JsonProperty("brand") String brand,
               @JsonProperty("model") String model,
               @JsonProperty("year") int yearOfManufacture,
               @JsonProperty("price") BigDecimal price,
               @JsonProperty("status") CarStatus status) {
        this.VINNumber = VINNumber;
        this.brand = brand;
        this.model = model;
        this.yearOfManufacture = yearOfManufacture;
        this.price = price;
        this.status = status;
    }

    public String getVINNumber() {
        return VINNumber;
    }

    public void setVINNumber(String VINNumber) {
        this.VINNumber = VINNumber;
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
        synchronized (statusLock) {
            return this.status;
        }
    }

    public void setStatus(CarStatus status) {
        synchronized (statusLock) {
            this.status = status;
        }
    }


    @Override
    public String toString() {
        return "Car{" +
                "VINNumber='" + VINNumber + '\'' +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", yearOfManufacture=" + yearOfManufacture +
                ", price=" + price +
                ", status=" + status +
                '}';
    }
}
