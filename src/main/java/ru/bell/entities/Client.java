package ru.bell.entities;
//●	Client - клиент
//○	Поля: ID, ФИО, номер паспорта, телефон

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Client {
    private int id;
    private String fullName;
    private String passportNumber;
    private String telephoneNumber;

    public Client() {
    }

    @JsonCreator
    public Client(@JsonProperty("passportNumber") String passportNumber,
                  @JsonProperty("fullName") String fullName,
                  @JsonProperty("phone") String phone) {
        this.passportNumber = passportNumber;
        this.fullName = fullName;
        this.telephoneNumber = phone;
    }



    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getTelephoneNumber() {
        return telephoneNumber;
    }

    public void setTelephoneNumber(String telephoneNumber) {
        this.telephoneNumber = telephoneNumber;
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", passportNumber='" + passportNumber + '\'' +
                ", telephoneNumber='" + telephoneNumber + '\'' +
                '}';
    }
}
