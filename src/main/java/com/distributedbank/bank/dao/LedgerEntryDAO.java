package com.distributedbank.bank.dao;

import com.distributedbank.bank.model.LedgerEntry;
import com.distributedbank.common.DatabaseManager;
import com.distributedbank.common.Money;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LedgerEntryDAO {

    public void save(LedgerEntry entry) {
        String sql = "INSERT INTO ledger_entries " +
                "(id, created_at, updated_at, entry_identifier, amount_val, amount_currency, transaction_ref_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, entry.getId());
            pstmt.setTimestamp(2, Timestamp.valueOf(entry.getCreatedAt()));
            pstmt.setTimestamp(3, Timestamp.valueOf(entry.getUpdatedAt()));
            pstmt.setString(4, entry.getEntryId());
            pstmt.setBigDecimal(5, entry.getAmount().getAmount());
            pstmt.setString(6, entry.getAmount().getCurrency());
            pstmt.setString(7, entry.getTransactionRefId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save ledger entry", e);
        }
    }

    public LedgerEntry findById(String id) {
        String sql = "SELECT * FROM ledger_entries WHERE entry_identifier = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToLedgerEntry(rs);
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ledger entry", e);
        }
    }

    public List<LedgerEntry> findAll() {
        String sql = "SELECT * FROM ledger_entries ORDER BY created_at DESC";
        List<LedgerEntry> entries = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                entries.add(mapResultSetToLedgerEntry(rs));
            }
            return entries;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to list ledger entries", e);
        }
    }

    public void deleteById(String id) {
        String sql = "DELETE FROM ledger_entries WHERE entry_identifier = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete ledger entry", e);
        }
    }

    private LedgerEntry mapResultSetToLedgerEntry(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String entryId = rs.getString("entry_identifier");
        Money amount = new Money(rs.getBigDecimal("amount_val"), rs.getString("amount_currency"));
        String transactionRefId = rs.getString("transaction_ref_id");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        LocalDateTime updatedAt = rs.getTimestamp("updated_at").toLocalDateTime();

        return new LedgerEntry(id, entryId, amount, transactionRefId, createdAt, updatedAt);
    }
}