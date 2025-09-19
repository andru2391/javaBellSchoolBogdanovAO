package ru.bell.entities;
//●	Payment - платёж по договору
//○	Поля: номер платежа, сумма, статус (оплачен/не оплачен)

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ru.bell.entities.enums.PaymentStatus;

import java.math.BigDecimal;

public class Payment {
    private int paymentNumber;
    private BigDecimal paymentSum;
    private PaymentStatus status;
    private final Object statusLock = new Object();

    public Payment() {
    }

    @JsonCreator
    public Payment(@JsonProperty("paymentNumber") int paymentNumber,
                   @JsonProperty("paymentSum") BigDecimal paymentSum) {
        this.paymentNumber = paymentNumber;
        this.paymentSum = paymentSum;
        this.status = PaymentStatus.NOT_PAID;
    }

    public int getPaymentNumber() {
        return paymentNumber;
    }
    public void setPaymentNumber(int paymentNumber) {
        this.paymentNumber = paymentNumber;
    }

    public BigDecimal getPaymentSum() {
        return paymentSum;
    }
    public void setPaymentSum(BigDecimal paymentSum) {
        this.paymentSum = paymentSum;
    }

    public PaymentStatus getStatus() {
        synchronized (statusLock) {
            return status;
        }
    }
    public void setStatus(PaymentStatus status) {
        synchronized (statusLock) {
            this.status = status;
        }
    }


    @Override
    public String toString() {
        return "Payment{" +
                "paymentNumber=" + paymentNumber +
                ", paymentSum=" + paymentSum +
                ", status=" + status +
                '}';
    }
}

