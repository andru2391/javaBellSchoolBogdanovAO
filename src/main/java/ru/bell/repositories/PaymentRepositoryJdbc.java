package ru.bell.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.model.Payment;
import ru.bell.model.enums.PaymentStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class PaymentRepositoryJdbc {
    private final JdbcTemplate jdbcTemplate;

    public PaymentRepositoryJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper для Payment
    private RowMapper<Payment> paymentRowMapper = new RowMapper<Payment>() {
        @Override
        public Payment mapRow(ResultSet rs, int rowNum) throws SQLException {
            Payment payment = new Payment();
            payment.setId(rs.getLong("id"));
            payment.setContractNumber(rs.getString("contract_number"));
            payment.setPaymentNumber(rs.getInt("payment_number"));
            payment.setPaymentSum(rs.getBigDecimal("amount"));
            payment.setStatus(PaymentStatus.valueOf(rs.getString("status")));
            return payment;
        }
    };

    // Сохранить платеж
    public Payment save(Payment payment) {
        if (payment.getId() == null) {
            // INSERT
            String sql = "INSERT INTO payments (contract_number, payment_number, amount, status) " +
                    "VALUES (?, ?, ?, ?) RETURNING id";

            Long generatedId = jdbcTemplate.queryForObject(sql, Long.class,
                    payment.getContractNumber(),
                    payment.getPaymentNumber(),
                    payment.getPaymentSum(),
                    payment.getStatus().toString());

            payment.setId(generatedId);
        } else {
            // UPDATE
            String sql = "UPDATE payments SET contract_number = ?, payment_number = ?, amount = ?, status = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    payment.getContractNumber(),
                    payment.getPaymentNumber(),
                    payment.getPaymentSum(),
                    payment.getStatus().toString(),
                    payment.getId());
        }
        return payment;
    }


    // Найти по номеру договора и номеру платежа
    public Payment findByContractNumberAndPaymentNumber(String contractNumber, int paymentNumber) {
        String sql = "SELECT * FROM payments WHERE contract_number = ? AND payment_number = ?";
        try {
            return jdbcTemplate.queryForObject(sql, paymentRowMapper, contractNumber, paymentNumber);
        } catch (Exception e) {
            return null;
        }
    }

    // Все платежи по договору
    public List<Payment> findByContractNumber(String contractNumber) {
        String sql = "SELECT * FROM payments WHERE contract_number = ? ORDER BY payment_number";
        return jdbcTemplate.query(sql, paymentRowMapper, contractNumber);
    }

    // Платежи по договору и статусу
    public List<Payment> findByContractNumberAndStatus(String contractNumber, PaymentStatus status) {
        String sql = "SELECT * FROM payments WHERE contract_number = ? AND status = ? ORDER BY payment_number";
        return jdbcTemplate.query(sql, paymentRowMapper, contractNumber, status.toString());
    }

    // Сохранить несколько платежей (для графика платежей)
    public void saveAll(List<Payment> payments) {
        for (Payment payment : payments) {
            save(payment);
        }
    }


}
