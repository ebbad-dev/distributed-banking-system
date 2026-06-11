package com.distributedbank.audit.dao;

import com.distributedbank.audit.model.*;
import com.distributedbank.common.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {

    private static final String INSERT_SQL = 
        "INSERT INTO audit_logs (" +
        "   id, created_at, updated_at, message, log_type, " +
        "   transaction_id, user_id, event_type, failure_type" +
        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL = 
        "SELECT * FROM audit_logs ORDER BY created_at DESC";

    public void save(AuditLog log) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL)) {
            
            // BaseEntity has getId(), so this works fine
            pstmt.setString(1, log.getId()); 
            pstmt.setTimestamp(2, Timestamp.valueOf(log.getCreatedAt()));
            pstmt.setTimestamp(3, Timestamp.valueOf(log.getUpdatedAt()));
            pstmt.setString(4, log.getMessage());

            if (log instanceof TransactionLog) {
                TransactionLog txLog = (TransactionLog) log;
                pstmt.setString(5, "TRANSACTION");
                pstmt.setString(6, txLog.getTransactionId());
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setNull(9, Types.VARCHAR);

            } else if (log instanceof SecurityLog) {
                SecurityLog secLog = (SecurityLog) log;
                pstmt.setString(5, "SECURITY");
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setString(7, secLog.getUserId());
                pstmt.setString(8, secLog.getEventType());
                pstmt.setNull(9, Types.VARCHAR);

            } else if (log instanceof FailureLog) {
                FailureLog failLog = (FailureLog) log;
                pstmt.setString(5, "FAILURE");
                pstmt.setString(6, failLog.getTransactionId());
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setString(9, failLog.getFailureType());

            } else {
                pstmt.setString(5, "GENERAL");
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setNull(9, Types.VARCHAR);
            }

            pstmt.executeUpdate();
        }
    }

    public List<AuditLog> findAll() throws SQLException {
        List<AuditLog> logs = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL)) {

            while (rs.next()) {
                String type = rs.getString("log_type");
                String msg = rs.getString("message");
                String dbId = rs.getString("id"); // Get ID from DB
                
                AuditLog log = null;

                if ("TRANSACTION".equals(type)) {
                    String txId = rs.getString("transaction_id");
                    log = new TransactionLog(msg, txId);
                } else if ("SECURITY".equals(type)) {
                    String userId = rs.getString("user_id");
                    String eventType = rs.getString("event_type");
                    log = new SecurityLog(msg, userId, eventType);
                } else if ("FAILURE".equals(type)) {
                    String failType = rs.getString("failure_type");
                    String txId = rs.getString("transaction_id");
                    log = new FailureLog(msg, failType, txId);
                } else {
                    log = new SecurityLog(msg, "SYSTEM", "GENERIC"); 
                }

                if (log != null) {
                    // ✅ FIXED: We use setId() because BaseEntity has it.
                    log.setId(dbId);
                                
                                       logs.add(log);
                }
            }
        }
        return logs;
    }
}