package com.distributedbank.bank.dao;

import com.distributedbank.bank.model.Bank;
import com.distributedbank.bank.model.Branch;
import com.distributedbank.common.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BankDAO {

    public void saveBank(Bank bank) {
        String sql = "INSERT INTO banks (id, bank_identifier, name, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, bank.getId());
            pstmt.setString(2, bank.getBankId());
            pstmt.setString(3, bank.getName());
            pstmt.setTimestamp(4, Timestamp.valueOf(bank.getCreatedAt()));
            pstmt.setTimestamp(5, Timestamp.valueOf(bank.getUpdatedAt()));
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save bank", e);
        }
    }

    public Optional<Bank> findById(String id) {
        String sql = "SELECT id, bank_identifier, name, created_at, updated_at FROM banks WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRowToBank(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find bank by ID", e);
        }
    }

    public Optional<Bank> findByBankIdentifier(String bankIdentifier) {
        String sql = "SELECT id, bank_identifier, name, created_at, updated_at FROM banks WHERE bank_identifier = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, bankIdentifier);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRowToBank(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find bank by Bank Identifier", e);
        }
    }

    private Bank mapRowToBank(ResultSet rs) throws SQLException {
        return new Bank(
                rs.getString("id"),
                rs.getString("bank_identifier"),
                rs.getString("name"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("updated_at", LocalDateTime.class)
        );
    }
    public List<Branch> findBranches(String bankId) {
    String sql = "SELECT * FROM branches WHERE bank_id = ?";
    List<Branch> branches = new ArrayList<>();
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, bankId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            branches.add(new Branch(
                rs.getString("id"),
                rs.getString("branch_identifier"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
            ));
        }
    } catch (SQLException e) {
        throw new RuntimeException("Failed to load branches", e);
    }
    return branches;
}
    public List<Bank> findAllBanks() {
        String sql = "SELECT id, bank_identifier, name, created_at, updated_at FROM banks";
        List<Bank> banks = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                banks.add(mapRowToBank(rs));
            }
            return banks;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to list banks", e);
        }
    }

}
