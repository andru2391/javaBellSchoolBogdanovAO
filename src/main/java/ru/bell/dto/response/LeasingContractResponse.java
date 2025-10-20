package ru.bell.dto.response;

import ru.bell.model.LeasingContract;
import ru.bell.model.enums.ContractStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class LeasingContractResponse {
    private String contractNumber;
    private CarResponse car;
    private ClientResponse client;
    private int contractDuration;
    private BigDecimal initialPayment;
    private int interestRate;
    private ContractStatus contractStatus;
    private List<PaymentResponse> paymentSchedule;

    public LeasingContractResponse() {
    }

    public LeasingContractResponse(LeasingContract contract) {
        this.contractNumber = contract.getContractNumber();
        this.car = new CarResponse(contract.getCar());
        this.client = new ClientResponse(contract.getClient());
        this.contractDuration = contract.getContractDuration();
        this.initialPayment = contract.getInitialPayment();
        this.interestRate = contract.getInterestRate();
        this.contractStatus = contract.getContractStatus();

        if (contract.getPaymentSchedule() != null) {
            this.paymentSchedule = contract.getPaymentSchedule().stream()
                    .map(PaymentResponse::new)
                    .collect(Collectors.toList());
        }
    }


    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public CarResponse getCar() {
        return car;
    }

    public void setCar(CarResponse car) {
        this.car = car;
    }

    public ClientResponse getClient() {
        return client;
    }

    public void setClient(ClientResponse client) {
        this.client = client;
    }

    public int getContractDuration() {
        return contractDuration;
    }

    public void setContractDuration(int contractDuration) {
        this.contractDuration = contractDuration;
    }

    public BigDecimal getInitialPayment() {
        return initialPayment;
    }

    public void setInitialPayment(BigDecimal initialPayment) {
        this.initialPayment = initialPayment;
    }

    public int getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(int interestRate) {
        this.interestRate = interestRate;
    }

    public ContractStatus getContractStatus() {
        return contractStatus;
    }

    public void setContractStatus(ContractStatus contractStatus) {
        this.contractStatus = contractStatus;
    }

    public List<PaymentResponse> getPaymentSchedule() {
        return paymentSchedule;
    }

    public void setPaymentSchedule(List<PaymentResponse> paymentSchedule) {
        this.paymentSchedule = paymentSchedule;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LeasingContractResponse that)) return false;
        return contractDuration == that.contractDuration && interestRate == that.interestRate && Objects.equals(contractNumber, that.contractNumber) && Objects.equals(car, that.car) && Objects.equals(client, that.client) && Objects.equals(initialPayment, that.initialPayment) && contractStatus == that.contractStatus && Objects.equals(paymentSchedule, that.paymentSchedule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contractNumber, car, client, contractDuration, initialPayment, interestRate, contractStatus, paymentSchedule);
    }
}
