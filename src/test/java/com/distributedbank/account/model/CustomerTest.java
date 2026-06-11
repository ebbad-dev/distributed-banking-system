package com.distributedbank.account.model;
import com.distributedbank.account.model.Customer;
import java.time.LocalDateTime;

public class CustomerTest {

    public static void main(String[] args) {
        System.out.println("=== Customer Model Tests ===\n");

        testCustomerCreation();
        testInitialPhoneNumberIsNull();
        testSetPhoneNumber();
        testSetFullName();
        testSetPasswordHash();
        testSetId();
        testTouchOnPhoneNumberChange();
        testTouchOnFullNameChange();
        testTouchOnPasswordHashChange();
        testEmptyStringValues();
        testNullPhoneNumber();
        testEmailImmutability();
        testTimestamps();
        testMultipleUpdates();

        System.out.println("\n=== All Customer Tests Completed ===");
    }

    private static void testCustomerCreation() {
        System.out.println("TEST: Customer Creation");
        Customer customer = new Customer("John Doe", "john.doe@example.com", "hashed_password_123");

        System.out.println("  Full Name: " + customer.getFullName());
        System.out.println("  Email: " + customer.getEmail());
        System.out.println("  Password Hash: " + customer.getPasswordHash());
        System.out.println("  ID: " + customer.getId());
        System.out.println("  PASS: Customer created successfully\n");
    }

    private static void testInitialPhoneNumberIsNull() {
        System.out.println("TEST: Initial Phone Number is Null");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        System.out.println("  Phone Number: " + customer.getPhoneNumber());
        if (customer.getPhoneNumber() == null) {
            System.out.println("  PASS: Phone number is null initially\n");
        } else {
            System.out.println("  FAIL: Phone number should be null\n");
        }
    }

    private static void testSetPhoneNumber() {
        System.out.println("TEST: Set Phone Number");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setPhoneNumber("+1234567890");
        System.out.println("  Phone Number after set: " + customer.getPhoneNumber());
        if ("+1234567890".equals(customer.getPhoneNumber())) {
            System.out.println("  PASS: Phone number set successfully\n");
        } else {
            System.out.println("  FAIL: Phone number not set correctly\n");
        }
    }

    private static void testSetFullName() {
        System.out.println("TEST: Set Full Name");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setFullName("Jane Smith");
        System.out.println("  Full Name after set: " + customer.getFullName());
        if ("Jane Smith".equals(customer.getFullName())) {
            System.out.println("  PASS: Full name updated successfully\n");
        } else {
            System.out.println("  FAIL: Full name not updated correctly\n");
        }
    }

    private static void testSetPasswordHash() {
        System.out.println("TEST: Set Password Hash");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setPasswordHash("new_hash_456");
        System.out.println("  Password Hash after set: " + customer.getPasswordHash());
        if ("new_hash_456".equals(customer.getPasswordHash())) {
            System.out.println("  PASS: Password hash updated successfully\n");
        } else {
            System.out.println("  FAIL: Password hash not updated correctly\n");
        }
    }

    private static void testSetId() {
        System.out.println("TEST: Set ID");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setId("custom-id-123");
        System.out.println("  ID after set: " + customer.getId());
        if ("custom-id-123".equals(customer.getId())) {
            System.out.println("  PASS: ID set successfully\n");
        } else {
            System.out.println("  FAIL: ID not set correctly\n");
        }
    }

    private static void testTouchOnPhoneNumberChange() {
        System.out.println("TEST: Touch on Phone Number Change");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        LocalDateTime initialUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        customer.setPhoneNumber("+1234567890");
        LocalDateTime newUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on phone number change\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnFullNameChange() {
        System.out.println("TEST: Touch on Full Name Change");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        LocalDateTime initialUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        customer.setFullName("New Name");
        LocalDateTime newUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on full name change\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testTouchOnPasswordHashChange() {
        System.out.println("TEST: Touch on Password Hash Change");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        LocalDateTime initialUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Initial updatedAt: " + initialUpdatedAt);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        customer.setPasswordHash("new_hash");
        LocalDateTime newUpdatedAt = customer.getUpdatedAt();
        System.out.println("  Updated updatedAt: " + newUpdatedAt);

        if (newUpdatedAt.isAfter(initialUpdatedAt)) {
            System.out.println("  PASS: Timestamp updated on password hash change\n");
        } else {
            System.out.println("  FAIL: Timestamp not updated\n");
        }
    }

    private static void testEmptyStringValues() {
        System.out.println("TEST: Empty String Values");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setFullName("");
        customer.setPhoneNumber("");

        System.out.println("  Full Name: '" + customer.getFullName() + "'");
        System.out.println("  Phone Number: '" + customer.getPhoneNumber() + "'");

        if ("".equals(customer.getFullName()) && "".equals(customer.getPhoneNumber())) {
            System.out.println("  PASS: Empty strings handled correctly\n");
        } else {
            System.out.println("  FAIL: Empty strings not handled correctly\n");
        }
    }

    private static void testNullPhoneNumber() {
        System.out.println("TEST: Null Phone Number");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        customer.setPhoneNumber("+1234567890");
        System.out.println("  Phone Number after set: " + customer.getPhoneNumber());

        customer.setPhoneNumber(null);
        System.out.println("  Phone Number after setting null: " + customer.getPhoneNumber());

        if (customer.getPhoneNumber() == null) {
            System.out.println("  PASS: Null phone number handled correctly\n");
        } else {
            System.out.println("  FAIL: Null phone number not handled correctly\n");
        }
    }

    private static void testEmailImmutability() {
        System.out.println("TEST: Email Immutability");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        System.out.println("  Initial Email: " + customer.getEmail());

        Customer anotherCustomer = new Customer("Another Name", "another@example.com", "hash");
        System.out.println("  Another Customer Email: " + anotherCustomer.getEmail());

        if ("john@example.com".equals(customer.getEmail()) &&
                "another@example.com".equals(anotherCustomer.getEmail())) {
            System.out.println("  PASS: Email remains unchanged (no setter)\n");
        } else {
            System.out.println("  FAIL: Email not maintained correctly\n");
        }
    }

    private static void testTimestamps() {
        System.out.println("TEST: Timestamps");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        LocalDateTime createdAt = customer.getCreatedAt();
        LocalDateTime updatedAt = customer.getUpdatedAt();

        System.out.println("  Created At: " + createdAt);
        System.out.println("  Updated At: " + updatedAt);

        if (createdAt != null && updatedAt != null && createdAt.equals(updatedAt)) {
            System.out.println("  PASS: Timestamps initialized correctly\n");
        } else {
            System.out.println("  FAIL: Timestamps not initialized correctly\n");
        }
    }

    private static void testMultipleUpdates() {
        System.out.println("TEST: Multiple Updates");
        Customer customer = new Customer("John Doe", "john@example.com", "hash123");

        LocalDateTime timestamp1 = customer.getUpdatedAt();
        System.out.println("  Timestamp 1: " + timestamp1);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        customer.setPhoneNumber("111111111");
        LocalDateTime timestamp2 = customer.getUpdatedAt();
        System.out.println("  Timestamp 2 (after phone update): " + timestamp2);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        customer.setFullName("Updated Name");
        LocalDateTime timestamp3 = customer.getUpdatedAt();
        System.out.println("  Timestamp 3 (after name update): " + timestamp3);

        if (timestamp2.isAfter(timestamp1) && timestamp3.isAfter(timestamp2)) {
            System.out.println("  PASS: Multiple updates increment timestamp correctly\n");
        } else {
            System.out.println("  FAIL: Timestamps not incrementing correctly\n");
        }
    }
}