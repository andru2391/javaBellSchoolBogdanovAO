package ru.bell.repositories;

import ru.bell.model.Payment;
import ru.bell.database.DatabaseManager;
import ru.bell.model.enums.PaymentStatus;
import ru.bell.utils.LogUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class PaymentRepository {
    private final DatabaseManager databaseManager;
    private final Map<String, List<Payment>> paymentSchedules;
    private boolean dataLoaded = false;


    public PaymentRepository() {
        this.databaseManager = DatabaseManager.getInstance();
        this.paymentSchedules = new HashMap<>();


    }

    // Гарантирует загрузку данных из БД
    private void ensureDataLoaded() {
        if (!DatabaseManager.getInstance().isInitialized()) {
            DatabaseManager.getInstance().waitForInitialization();
        }
        if (!dataLoaded) {
            loadAllPaymentSchedulesFromDatabase();
            dataLoaded = true;
        }
    }

    // Загрузка всех графиков платежей из БД в память
    private void loadAllPaymentSchedulesFromDatabase() {
        String sql = "SELECT contract_number, payment_number, amount, status FROM payments ORDER BY contract_number, payment_number";

        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String contractNumber = rs.getString("contract_number");
                Payment payment = mapResultSetToPayment(rs);

                // Добавляем платеж в соответствующий график
                paymentSchedules.computeIfAbsent(contractNumber, k -> new ArrayList<>()).add(payment);
            }

        } catch (SQLException e) {
            System.out.println("Ошибка при загрузке графиков платежей из БД: " + e.getMessage());
        }
    }

    // Сохранить график платежей для договора
    public boolean savePaymentSchedule(String contractNumber, List<Payment> payments) {
        if (contractNumber == null || payments == null || payments.isEmpty()) {
            return false;
        }
        ensureDataLoaded();

        // Сначала сохраняем в БД
        String sql = "INSERT INTO payments (contract_number, payment_number, amount, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            for (Payment payment : payments) {
                stmt.setString(1, contractNumber);
                stmt.setInt(2, payment.getPaymentNumber());
                stmt.setBigDecimal(3, payment.getPaymentSum());
                stmt.setString(4, payment.getStatus().name());
                stmt.addBatch();
            }

            int[] results = stmt.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);

            // Проверяем успешность вставки
            for (int result : results) {
                if (result != Statement.SUCCESS_NO_INFO && result <= 0) {
                    return false;
                }
            }

            // Затем сохраняем в кэш
            paymentSchedules.put(contractNumber, new ArrayList<>(payments));
            return true;

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при сохранении графика платежей: {} ", e.getMessage());
            System.out.println("Ошибка при сохранении графика платежей: " + e.getMessage());
            return false;
        }
    }

    // Получить график платежей по номеру договора
    public List<Payment> getPaymentScheduleByContractNumber(String contractNumber) {
        if (contractNumber == null) {
            return new ArrayList<>();
        }
        ensureDataLoaded();
        return new ArrayList<>(paymentSchedules.getOrDefault(contractNumber, new ArrayList<>()));
    }

    // Обновить статус платежа
    public boolean updatePaymentStatus(String contractNumber, int paymentNumber, PaymentStatus status) {
        if (contractNumber == null) return false;
        ensureDataLoaded();

        // Сначала обновляем в БД
        String sql = "UPDATE payments SET status = ? WHERE contract_number = ? AND payment_number = ?";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setString(2, contractNumber);
            stmt.setInt(3, paymentNumber);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                // Затем обновляем в кэше
                updatePaymentStatusInCache(contractNumber, paymentNumber, status);
                return true;
            }

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при обновлении статуса платежа: {} ", e.getMessage());
            System.out.println("Ошибка при обновлении статуса платежа: " + e.getMessage());
        }
        return false;
    }

    // Обновление статуса платежа в кэше
    private void updatePaymentStatusInCache(String contractNumber, int paymentNumber, PaymentStatus status) {
        List<Payment> payments = paymentSchedules.get(contractNumber);
        if (payments != null) {
            for (Payment payment : payments) {
                if (payment.getPaymentNumber() == paymentNumber) {
                    payment.setStatus(status);
                    break;
                }
            }
        }
    }





    // Проверить существование платежей для договора
    public boolean paymentScheduleExists(String contractNumber) {
        if (contractNumber == null) return false;

        ensureDataLoaded();
        return paymentSchedules.containsKey(contractNumber);
    }

    // Удалить график платежей по договору
    public boolean deletePaymentSchedule(String contractNumber) {
        if (contractNumber == null) return false;
        ensureDataLoaded();

        // Сначала удаляем из БД
        String sql = "DELETE FROM payments WHERE contract_number = ?";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, contractNumber);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                // Затем удаляем из кэша
                paymentSchedules.remove(contractNumber);
                return true;
            }

        } catch (SQLException e) {
            LogUtil.ERROR_LOGGER.error("Ошибка при удалении графика платежей: {} ", e.getMessage());
            System.out.println("Ошибка при удалении графика платежей: " + e.getMessage());
        }
        return false;
    }


    // Вспомогательный метод для маппинга ResultSet в Payment
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        int paymentNumber = rs.getInt("payment_number");
        BigDecimal amount = rs.getBigDecimal("amount");
        PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));

        Payment payment = new Payment(paymentNumber, amount);
        payment.setStatus(status);
        return payment;
    }
}
