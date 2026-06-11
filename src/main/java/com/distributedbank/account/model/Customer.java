package com.distributedbank.account.model;

import com.distributedbank.common.BaseEntity;

public class Customer extends BaseEntity {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String passwordHash;

    public Customer(String fullName, String email, String passwordHash) {
        super();
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPasswordHash() { return passwordHash; }

    public void setPhoneNumber(String phone) {
        this.phoneNumber = phone;
        this.touch();
    }

    // Added setters needed for update operations
    public void setFullName(String fullName) {
        this.fullName = fullName;
        this.touch();
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        this.touch();
    }

    // CRITICAL: Expose setId for DAO to restore ID from database
    // Without this, CustomerDAO.findById() will create customers with wrong IDs
    // and updates will fail (same issue we fixed in Account)
    public void setId(String id) {
        super.setId(id);
    }
}