package ru.bell.model;


import ru.bell.model.enums.PaymentStatus;

import java.math.BigDecimal;

public class Payment {

    private Long id;

    private String contractNumber;

    private int paymentNumber;

    private BigDecimal paymentSum;

    private PaymentStatus status;

    public Payment() {
        this.status = PaymentStatus.NOT_PAID;
    }

    public Payment(String contractNumber, int paymentNumber, BigDecimal paymentSum) {
        this.contractNumber = contractNumber;
        this.paymentNumber = paymentNumber;
        this.paymentSum = paymentSum;
        this.status = PaymentStatus.NOT_PAID;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }

    public int getPaymentNumber() { return paymentNumber; }
    public void setPaymentNumber(int paymentNumber) { this.paymentNumber = paymentNumber; }

    public BigDecimal getPaymentSum() { return paymentSum; }
    public void setPaymentSum(BigDecimal paymentSum) { this.paymentSum = paymentSum; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
}

