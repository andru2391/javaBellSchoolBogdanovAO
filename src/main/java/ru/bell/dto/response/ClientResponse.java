package ru.bell.dto.response;

import ru.bell.model.Client;

import java.util.Objects;

public class ClientResponse {
    private Integer id;
    private String fullName;
    private String passportNumber;
    private String telephoneNumber;

    public ClientResponse() {
    }

    public ClientResponse(Client client) {
        this.id = client.getId();
        this.fullName = client.getFullName();
        this.passportNumber = client.getPassportNumber();
        this.telephoneNumber = client.getTelephoneNumber();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClientResponse that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(fullName, that.fullName) && Objects.equals(passportNumber, that.passportNumber) && Objects.equals(telephoneNumber, that.telephoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fullName, passportNumber, telephoneNumber);
    }
}