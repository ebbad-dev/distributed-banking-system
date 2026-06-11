package com.distributedbank.bank.dao;

import com.distributedbank.bank.model.Branch;
import com.distributedbank.common.DatabaseManager;
import java.time.LocalDateTime;
import java.util.Optional;

import java.sql.*;

public class BranchDAO {

    public void saveBranch(Branch branch, String bankId) {
        String sql = "INSERT INTO branches (id, branch_identifier, bank_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, branch.getId());
            pstmt.setString(2, branch.getBranchId());
            pstmt.setString(3, bankId);
            pstmt.setObject(4, Timestamp.valueOf(branch.getCreatedAt()));
            pstmt.setObject(5, Timestamp.valueOf(branch.getUpdatedAt()));
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save branch", e);
        }
    }

   public Optional<Branch> findById(String branchId) {
        String sql = "SELECT id, branch_identifier, created_at, updated_at FROM branches WHERE branch_identifier = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, branchId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Branch branch = mapRowToBranch(rs);
                return Optional.of(branch);
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find branch", e);
        }
    }

    // Helper method to map ResultSet to Branch
    private Branch mapRowToBranch(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String branchIdentifier = rs.getString("branch_identifier");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        LocalDateTime updatedAt = rs.getTimestamp("updated_at").toLocalDateTime();

        return new Branch(id, branchIdentifier, createdAt, updatedAt);
    }
}