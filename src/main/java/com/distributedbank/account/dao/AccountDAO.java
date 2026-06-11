package com.distributedbank.account.dao;

import com.distributedbank.account.model.*;
import com.distributedbank.common.DatabaseManager;
import com.distributedbank.common.Money;

import java.sql.*;
import java.math.BigDecimal;

public class AccountDAO {

    private final CustomerDAO customerDAO;

    public AccountDAO(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }
    public CustomerDAO getCustomerDAO() {
    return this.customerDAO;
}


    /**
     * Save a new account to the database
     */
    public void save(Account account, String branchId) {
        if (account == null || account.getCustomer() == null) {
            throw new IllegalArgumentException("Account and Customer cannot be null");
        }

        String query = "INSERT INTO accounts (id, created_at, updated_at, state, balance_amount, balance_currency, " +
                "account_type, customer_id, branch_id, interest_rate, overdraft_limit_amount, overdraft_limit_currency) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, account.getId());
            stmt.setString(2, account.getCreatedAt().toString());
            stmt.setString(3, account.getUpdatedAt().toString());
            stmt.setString(4, account.getState().name());
            stmt.setBigDecimal(5, account.getBalance().getAmount());
            stmt.setString(6, account.getBalance().getCurrency());

            if (account instanceof SavingsAccount) {
                stmt.setString(7, "SAVINGS");
            } else if (account instanceof CurrentAccount) {
                stmt.setString(7, "CURRENT");
            } else {
                throw new IllegalArgumentException("Unknown account type");
            }

            stmt.setString(8, account.getCustomer().getId());
            if (branchId != null) {
                stmt.setString(9, branchId);
            } else {
                stmt.setNull(9, Types.VARCHAR);
            }

            if (account instanceof SavingsAccount) {
                stmt.setDouble(10, ((SavingsAccount) account).getInterestRate());
                stmt.setNull(11, Types.DECIMAL);
                stmt.setNull(12, Types.VARCHAR);
            } else if (account instanceof CurrentAccount) {
                stmt.setNull(10, Types.DOUBLE);
                stmt.setBigDecimal(11, ((CurrentAccount) account).getOverdraftLimit().getAmount());
                stmt.setString(12, ((CurrentAccount) account).getOverdraftLimit().getCurrency());
            }

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to save account", e);
        }
    }

    /**
     * Update an existing account
     */
    public void update(Account account) {
        if (account == null || account.getId() == null) {
            throw new IllegalArgumentException("Account and Account ID cannot be null");
        }

        String query = "UPDATE accounts SET updated_at = ?, state = ?, balance_amount = ?, balance_currency = ?, " +
                "interest_rate = ?, overdraft_limit_amount = ?, overdraft_limit_currency = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, account.getUpdatedAt().toString());
            stmt.setString(2, account.getState().name());
            stmt.setBigDecimal(3, account.getBalance().getAmount());
            stmt.setString(4, account.getBalance().getCurrency());

            if (account instanceof SavingsAccount) {
                stmt.setDouble(5, ((SavingsAccount) account).getInterestRate());
                stmt.setNull(6, Types.DECIMAL);
                stmt.setNull(7, Types.VARCHAR);
            } else if (account instanceof CurrentAccount) {
                stmt.setNull(5, Types.DOUBLE);
                stmt.setBigDecimal(6, ((CurrentAccount) account).getOverdraftLimit().getAmount());
                stmt.setString(7, ((CurrentAccount) account).getOverdraftLimit().getCurrency());
            } else {
                stmt.setNull(5, Types.DOUBLE);
                stmt.setNull(6, Types.DECIMAL);
                stmt.setNull(7, Types.VARCHAR);
            }

            stmt.setString(8, account.getId());
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("No account found with ID: " + account.getId());
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to update account", e);
        }
    }

    /**
     * Find account by ID
     */
    public Account findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be null or empty");
        }

        String query = "SELECT * FROM accounts WHERE id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseManager.getConnection();
            stmt = conn.prepareStatement(query);
            stmt.setString(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                // Read ALL data from ResultSet FIRST
                String accountId = rs.getString("id");
                String accountType = rs.getString("account_type");
                String customerId = rs.getString("customer_id");
                BigDecimal balanceAmount = rs.getBigDecimal("balance_amount");
                String balanceCurrency = rs.getString("balance_currency");
                String stateStr = rs.getString("state");
                Double interestRate = null;
                BigDecimal overdraftAmount = null;
                String overdraftCurrency = null;

                if ("SAVINGS".equals(accountType)) {
                    interestRate = rs.getDouble("interest_rate");
                } else if ("CURRENT".equals(accountType)) {
                    overdraftAmount = rs.getBigDecimal("overdraft_limit_amount");
                    overdraftCurrency = rs.getString("overdraft_limit_currency");
                }

                // Fetch customer using separate connection
                Customer customer = customerDAO.findById(customerId);
                if (customer == null) {
                    throw new RuntimeException("Customer not found with ID: " + customerId);
                }

                Money balance = new Money(balanceAmount, balanceCurrency);
                AccountState state = AccountState.valueOf(stateStr);
                Account account;

                if ("SAVINGS".equals(accountType)) {
                    account = new SavingsAccount(balance, state, interestRate);
                } else if ("CURRENT".equals(accountType)) {
                    Money overdraftLimit = new Money(overdraftAmount, overdraftCurrency);
                    account = new CurrentAccount(balance, state, overdraftLimit);
                } else {
                    throw new RuntimeException("Unknown account type: " + accountType);
                }

                account.setCustomer(customer);

                // CRITICAL FIX: Restore the ID from database
                // Without this line, the account has a random UUID generated in BaseEntity constructor
                // and update() will fail because it uses the wrong ID
                account.setId(accountId);

                return account;
            }

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to find account by ID", e);
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException ignored) {}
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }
}