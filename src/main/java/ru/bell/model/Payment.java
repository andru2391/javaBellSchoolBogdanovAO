package ru.bell.model;

import jakarta.persistence.*;
import ru.bell.model.enums.PaymentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "payments")
public class Payment {

    @Embeddable
    public static class PaymentId implements Serializable {
        @ManyToOne(fetch = LAZY)
        @JoinColumn(name = "contract_number", nullable = false)
        private LeasingContract contract;

        @Column(name = "payment_number", nullable = false)
        private Integer paymentNumber;

        public PaymentId() {
        }

        public PaymentId(LeasingContract contract, Integer paymentNumber) {
            this.contract = contract;
            this.paymentNumber = paymentNumber;
        }

        public LeasingContract getContract() {
            return contract;
        }

        public void setContract(LeasingContract contract) {
            this.contract = contract;
        }

        public Integer getPaymentNumber() {
            return paymentNumber;
        }

        public void setPaymentNumber(Integer paymentNumber) {
            this.paymentNumber = paymentNumber;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PaymentId)) return false;
            PaymentId that = (PaymentId) o;
            return Objects.equals(contract, that.contract) &&
                    Objects.equals(paymentNumber, that.paymentNumber);
        }

        @Override
        public int hashCode() {
            return Objects.hash(contract, paymentNumber);
        }
    }

    @EmbeddedId
    private PaymentId id;

    @Column(name = "payment_sum", nullable = false)
    private BigDecimal paymentSum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status = PaymentStatus.NOT_PAID;

    public Payment() {
    }

    public Payment(LeasingContract contract, Integer paymentNumber, BigDecimal paymentSum) {
        this.id = new PaymentId(contract, paymentNumber);
        this.paymentSum = paymentSum;
    }

    // Геттеры/сеттеры
    public PaymentId getId() {
        return id;
    }

    public void setId(PaymentId id) {
        this.id = id;
    }

    public LeasingContract getContract() {
        return id != null ? id.getContract() : null;
    }

    public Integer getPaymentNumber() {
        return id != null ? id.getPaymentNumber() : null;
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
}

