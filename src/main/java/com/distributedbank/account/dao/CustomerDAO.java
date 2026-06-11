package com.distributedbank.account.dao;

import com.distributedbank.account.model.Customer;
import com.distributedbank.common.DatabaseManager;

import java.sql.*;

public class CustomerDAO {

    

    public CustomerDAO() {}
       

    /**
     * Save a new customer to the database
     */
    public void save(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        String query = "INSERT INTO customers (id, created_at, updated_at, full_name, password_hash) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
            PreparedStatement stmt = connection.prepareStatement(query)) { 
            stmt.setString(1, customer.getId());
            stmt.setString(2, customer.getCreatedAt().toString());
            stmt.setString(3, customer.getUpdatedAt().toString());
            stmt.setString(4, customer.getFullName());
            stmt.setString(5, customer.getPasswordHash());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to save customer", e);
        }
    }

    /**
     * Find customer by ID
     */
    public Customer findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }

        String query = "SELECT * FROM customers WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) { 
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Customer(
                    rs.getString("full_name"),
                    "", // email not in schema
                    rs.getString("password_hash")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to find customer by ID", e);
        }
        return null;
    }

    /**
     * Update an existing customer
     */
    public void update(Customer customer) {
        if (customer == null || customer.getId() == null) {
            throw new IllegalArgumentException("Customer and Customer ID cannot be null");
        }

        String query = "UPDATE customers SET updated_at = ?, full_name = ?, password_hash = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();   
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, customer.getUpdatedAt().toString());
            stmt.setString(2, customer.getFullName());
            stmt.setString(3, customer.getPasswordHash());
            stmt.setString(4, customer.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to update customer", e);
        }
    }

    /**
     * Delete a customer
     */
    public void delete(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }

        String query = "DELETE FROM customers WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to delete customer", e);
        }
    }
}