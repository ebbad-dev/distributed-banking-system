// com.distributedbank.transaction.dao.TransactionDAO
package com.distributedbank.transaction.dao;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.DatabaseManager;
import com.distributedbank.transaction.model.*;
import com.distributedbank.common.Money;
import com.distributedbank.account.dao.AccountDAO; // Dependency on AccountDAO for lookup
import com.distributedbank.account.model.Account; // Abstract Account

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.*;
import java.time.LocalDateTime;

public class TransactionDAO {
    private final AccountDAO accountDAO;
    public TransactionDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public void save(Transaction t) throws SQLException {
        String sql = """
            INSERT OR REPLACE INTO transactions (
                id, created_at, updated_at, amount_val, amount_currency, state, 
                transaction_category, source_account_id, destination_account_id,
                source_debited, destination_credited, remote_sent, remote_confirmed, destination_bank_id
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, t.getId());
            pstmt.setTimestamp(2, Timestamp.valueOf(t.getCreatedAt()));
            pstmt.setTimestamp(3, Timestamp.valueOf(t.getUpdatedAt()));
            pstmt.setBigDecimal(4, t.getAmount().getAmount());
            pstmt.setString(5, t.getAmount().getCurrency());
            pstmt.setString(6, t.getState().name());

            pstmt.setString(7, getCategory(t));

            pstmt.setString(8, t.getSourceAccount().getId());
            pstmt.setString(9, t.getDestinationAccount().getId());

            // Use reflection because fields are protected/private and we cannot modify the model classes
            boolean sourceDebited = getFlag(t, "sourceDebited");
            boolean destinationCredited = getFlag(t, "destinationCredited");
            pstmt.setBoolean(10, sourceDebited);
            pstmt.setBoolean(11, destinationCredited);

            boolean remoteSent = false;
            boolean remoteConfirmed = false;
            String destinationBankId = null;

            if (t instanceof InterBankTransaction inter) {
                remoteSent = getFlag(inter, "remoteSent");
                remoteConfirmed = getFlag(inter, "remoteConfirmed");
                destinationBankId = inter.getDestinationBankId();
            }

            pstmt.setBoolean(12, remoteSent);
            pstmt.setBoolean(13, remoteConfirmed);
            pstmt.setString(14, destinationBankId);

            pstmt.executeUpdate();
        }
    }

    public void updateState(Transaction t) throws SQLException {
        // Focused update - only state + progress flags + timestamp (most common after execute/rollback)
        String sql = """
            UPDATE transactions SET 
                state = ?, updated_at = ?, 
                source_debited = ?, destination_credited = ?,
                remote_sent = ?, remote_confirmed = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, t.getState().name());
            pstmt.setTimestamp(2, Timestamp.valueOf(t.getUpdatedAt()));

            boolean sourceDebited = getFlag(t, "sourceDebited");
            boolean destinationCredited = getFlag(t, "destinationCredited");
            pstmt.setBoolean(3, sourceDebited);
            pstmt.setBoolean(4, destinationCredited);

            boolean remoteSent = false;
            boolean remoteConfirmed = false;
            if (t instanceof InterBankTransaction inter) {
                remoteSent = getFlag(inter, "remoteSent");
                remoteConfirmed = getFlag(inter, "remoteConfirmed");
            }
            pstmt.setBoolean(5, remoteSent);
            pstmt.setBoolean(6, remoteConfirmed);

            pstmt.setString(7, t.getId());
            pstmt.executeUpdate();
        }
    }

    public Transaction findById(String id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) return null;

            Money amount = new Money(rs.getBigDecimal("amount_val"), rs.getString("amount_currency"));
            String sourceId = rs.getString("source_account_id");
            String destId = rs.getString("destination_account_id");
            String dbId = rs.getString("id");
            LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
            LocalDateTime updatedAt = rs.getTimestamp("updated_at").toLocalDateTime();

            Account sourceAccount = accountDAO.findById(sourceId);
            Account destinationAccount = accountDAO.findById(destId);

            if (sourceAccount == null || destinationAccount == null) {
                System.err.println("Account not found during transaction reconstruction");
            }

            Transaction t;
            String category = rs.getString("transaction_category");

            if ("INTRA".equals(category)) {
                t = new IntraBankTransaction(amount, sourceAccount, destinationAccount);
            } else {
                String destBankId = rs.getString("destination_bank_id");
                t = new InterBankTransaction(amount, sourceAccount, destinationAccount, destBankId);
            }

            // Restore BaseEntity final fields
            setFinalField(t, "id", dbId, BaseEntity.class);
            setFinalField(t, "createdAt", createdAt, BaseEntity.class);
            setProtectedField(t, "updatedAt", updatedAt);  // protected non-final

            // Restore state and progress flags (NOW AFTER t is created)
            setProtectedField(t, "state", TransactionState.valueOf(rs.getString("state")));
            setFlag(t, "sourceDebited", rs.getBoolean("source_debited"));
            setFlag(t, "destinationCredited", rs.getBoolean("destination_credited"));

            if (t instanceof InterBankTransaction inter) {
                setFlag(inter, "remoteSent", rs.getBoolean("remote_sent"));
                setFlag(inter, "remoteConfirmed", rs.getBoolean("remote_confirmed"));
            }

            return t;
        }
    }

//Additional methods
    private boolean getFlag(Transaction t, String fieldName) {
        try {
            Field field = fieldName.startsWith("remote")
                    ? t.getClass().getDeclaredField(fieldName)
                    : Transaction.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getBoolean(t);
        } catch (Exception e) {
            return false;
        }
    }

    private void setFlag(Transaction t, String fieldName, boolean value) {
        try {
            Field field = fieldName.startsWith("remote")
                    ? t.getClass().getDeclaredField(fieldName)
                    : Transaction.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setBoolean(t, value);
        } catch (Exception ignored) {}
    }

    private void setFinalField(Object obj, String fieldName, Object value, Class<?> clazz) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);

            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

            field.set(obj, value);
        } catch (Exception e) {
            System.err.println("Failed to set final field " + fieldName + ": " + e.getMessage());
        }
    }

    private void setProtectedField(Object obj, String fieldName, Object value) {
        try {
            Field f = BaseEntity.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(obj, value);
        } catch (Exception ignored) {}
    }

    private String getCategory(Transaction t) {
        if (t instanceof IntraBankTransaction) {
            return "INTRA";
        } else if (t instanceof InterBankTransaction) {
            return "INTER";
        } else {
            throw new IllegalArgumentException("Unknown transaction type: " + t.getClass().getName());
        }
    }
}