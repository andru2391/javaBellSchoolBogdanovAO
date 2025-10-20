package ru.bell.dto.response;

import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.Objects;

public class PaymentResponse {
    private Integer paymentNumber;
    private BigDecimal paymentSum;
    private PaymentStatus status;

    public PaymentResponse() {
    }

    public PaymentResponse(Payment payment) {
        this.paymentNumber = payment.getPaymentNumber();
        this.paymentSum = payment.getPaymentSum();
        this.status = payment.getStatus();
    }

    public Integer getPaymentNumber() {
        return paymentNumber;
    }

    public void setPaymentNumber(Integer paymentNumber) {
        this.paymentNumber = paymentNumber;
    }

    public BigDecimal getPaymentSum() {
        return paymentSum;
    }

    public void setPaymentSum(BigDecimal paymentSum) {
        this.paymentSum = paymentSum;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentResponse that)) return false;
        return Objects.equals(paymentNumber, that.paymentNumber) && Objects.equals(paymentSum, that.paymentSum) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentNumber, paymentSum, status);
    }
}