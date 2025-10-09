package ru.bell.model;

import jakarta.persistence.*;
import ru.bell.model.enums.PaymentStatus;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contract_number", nullable = false, length = 20)
    private String contractNumber;

    @Column(name = "payment_number", nullable = false)
    private int paymentNumber;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paymentSum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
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

