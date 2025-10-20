package ru.bell.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import ru.bell.model.enums.ContractStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "contracts")
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeasingContract {
    @Id
    @Column(name = "contract_number")
    private String contractNumber;

    @ManyToOne
    @JoinColumn(name = "vin", nullable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "contract_duration", nullable = false)
    private int contractDuration;

    @Column(name = "initial_payment", nullable = false)
    private BigDecimal initialPayment;

    @Column(name = "interest_rate", nullable = false)
    private int interestRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_status", nullable = false)
    private ContractStatus contractStatus;

    @OneToMany(mappedBy = "id.contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> paymentSchedule;

    public LeasingContract() {
    }

    @JsonCreator
    public LeasingContract(@JsonProperty("contractNumber") String contractNumber,
                           @JsonProperty("car") Car car,
                           @JsonProperty("client") Client client,
                           @JsonProperty("contractDuration") int contractDuration,
                           @JsonProperty("initialPayment") BigDecimal initialPayment,
                           @JsonProperty("interestRate") int interestRate,
                           @JsonProperty("contractStatus") ContractStatus contractStatus,
                           @JsonProperty("paymentSchedule") List<Payment> paymentSchedule) {
        this.contractNumber = contractNumber;
        this.car = car;
        this.client = client;
        this.contractDuration = contractDuration;
        this.initialPayment = initialPayment;
        this.interestRate = interestRate;
        this.contractStatus = contractStatus;
        this.paymentSchedule = paymentSchedule;
    }


    public void generatePaymentSchedule() {
        BigDecimal carPrice = car.getPrice();
        BigDecimal financingAmount = carPrice.subtract(initialPayment);

        // Месячная процентная ставка
        BigDecimal monthlyRate = BigDecimal.valueOf(interestRate)
                .divide(BigDecimal.valueOf(100), 10, BigDecimal.ROUND_HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, BigDecimal.ROUND_HALF_UP);

        // (1 + monthlyRate)^contractDuration
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal temp = onePlusRate.pow(contractDuration);

        BigDecimal divider = temp.subtract(BigDecimal.ONE);
        BigDecimal monthlyPayment = financingAmount.multiply(monthlyRate).divide(divider, 10, BigDecimal.ROUND_HALF_UP);

        for (int i = 1; i <= contractDuration; i++) {
            Payment payment = new Payment(this, i, monthlyPayment);
            paymentSchedule.add(payment);
        }
    }

    public Payment getPayment(int paymentNumber) {
        if (paymentNumber > 0 && paymentNumber <= paymentSchedule.size()) {
            return paymentSchedule.get(paymentNumber - 1);
        }
        return null;
    }


    public boolean isPaymentAmountValid(int paymentNumber, BigDecimal paidAmount) {
        Payment payment = getPayment(paymentNumber);
        if (payment == null) {
            return false;
        }
        // Проверяем, что оплачена точно нужная сумма
        return paidAmount.compareTo(payment.getPaymentSum()) == 0;
    }



    public String getContractNumber() {
        return contractNumber;
    }
    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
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

    public List<Payment> getPaymentSchedule() {
        return paymentSchedule;
    }

    public void setPaymentSchedule(List<Payment> paymentSchedule) {
        this.paymentSchedule = paymentSchedule;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LeasingContract that)) return false;
        return Objects.equals(contractNumber, that.contractNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(contractNumber);
    }

    @Override
    public String toString() {
        return "LeasingContract{" +
                "contractNumber='" + contractNumber + '\'' +
                ", car=" + car +
                ", client=" + client +
                ", contractDuration=" + contractDuration +
                ", initialPayment=" + initialPayment +
                ", interestRate=" + interestRate +
                ", contractStatus=" + contractStatus +
                ", paymentSchedule=" + paymentSchedule +
                '}';
    }
}







