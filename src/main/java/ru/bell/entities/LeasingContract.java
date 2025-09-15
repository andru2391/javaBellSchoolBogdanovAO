package ru.bell.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import ru.bell.entities.enums.ContractStatus;
import ru.bell.entities.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.ArrayList;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LeasingContract {
    private String contractNumber;
    private Car car;
    private Client client;
    private int contractDuration;
    private BigDecimal initialPayment;
    private int interestRate;
    private ContractStatus contractStatus;
    private ArrayList<Payment> paymentSchedule;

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
                           @JsonProperty("paymentSchedule") ArrayList<Payment> paymentSchedule) {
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

        // coefficient = (monthlyRate * temp) / (temp - 1)
        BigDecimal numerator = monthlyRate.multiply(temp);
        BigDecimal denominator = temp.subtract(BigDecimal.ONE);
        BigDecimal coefficient = numerator.divide(denominator, 10, BigDecimal.ROUND_HALF_UP);

        BigDecimal monthlyPayment = financingAmount.multiply(coefficient)
                .setScale(2, BigDecimal.ROUND_HALF_UP);

        for (int i = 1; i <= contractDuration; i++) {
            Payment payment = new Payment(i, monthlyPayment);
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

    public ArrayList<Payment> getPaymentSchedule() {
        return paymentSchedule;
    }

    public void setPaymentSchedule(ArrayList<Payment> paymentSchedule) {
        this.paymentSchedule = paymentSchedule;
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







