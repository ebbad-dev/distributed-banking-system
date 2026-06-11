package com.distributedbank.account.dao;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.Customer;

public class CustomerDAOTest {

    public static void main(String[] args) {
        System.out.println("=== TESTING CUSTOMER DAO ===\n");

        CustomerDAO customerDAO = new CustomerDAO();

        // Test 1: Save a new customer
        test1_SaveCustomer(customerDAO);

        // Test 2: Find customer by ID
        test2_FindCustomerById(customerDAO);

        // Test 3: Update customer
        test3_UpdateCustomer(customerDAO);

        // Test 4: Delete customer
        test4_DeleteCustomer(customerDAO);

        // Test 5: Find non-existent customer
        test5_FindNonExistentCustomer(customerDAO);

        // Test 6: Save customer with null (should fail)
        test6_SaveNullCustomer(customerDAO);

        // Test 7: Update customer with null ID (should fail)
        test7_UpdateCustomerNullId(customerDAO);

        // Test 8: Delete with null ID (should fail)
        test8_DeleteWithNullId(customerDAO);

        // Test 9: Save multiple customers
        test9_SaveMultipleCustomers(customerDAO);

        // Test 10: Verify ID persistence after retrieval
        test10_VerifyIdPersistence(customerDAO);

        System.out.println("\n=== ALL CUSTOMER DAO TESTS COMPLETED ===");
    }

    private static void test1_SaveCustomer(CustomerDAO customerDAO) {
        System.out.println("--- Test 1: Save a New Customer ---");
        try {
            Customer customer = new Customer("John Doe", "john@example.com", "hashedPassword123");
            String originalId = customer.getId();

            customerDAO.save(customer);

            System.out.println("✓ Customer saved successfully!");
            System.out.println("  Customer ID: " + originalId);
            System.out.println("  Name: " + customer.getFullName());
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test2_FindCustomerById(CustomerDAO customerDAO) {
        System.out.println("--- Test 2: Find Customer by ID ---");
        try {
            // First create a customer
            Customer customer = new Customer("Jane Smith", "jane@example.com", "password456");
            String customerId = customer.getId();
            customerDAO.save(customer);

            // Now find it
            Customer foundCustomer = customerDAO.findById(customerId);

            if (foundCustomer != null) {
                System.out.println("✓ Customer found!");
                System.out.println("  Name: " + foundCustomer.getFullName());
                System.out.println("  Password Hash: " + foundCustomer.getPasswordHash());

                // Check if the ID was properly restored
                System.out.println("  Original ID: " + customerId);
                System.out.println("  Found ID: " + foundCustomer.getId());
                System.out.println("  IDs match? " + customerId.equals(foundCustomer.getId()));
            } else {
                System.out.println("✗ Customer not found!");
            }
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test3_UpdateCustomer(CustomerDAO customerDAO) {
        System.out.println("--- Test 3: Update Customer ---");
        try {
            // Create and save customer
            Customer customer = new Customer("Mike Johnson", "mike@example.com", "oldPassword");
            String customerId = customer.getId();
            customerDAO.save(customer);

            // Retrieve customer
            Customer retrievedCustomer = customerDAO.findById(customerId);
            System.out.println("Original name: " + retrievedCustomer.getFullName());

            // Update customer details
            retrievedCustomer.setFullName("Michael Johnson");
            retrievedCustomer.setPasswordHash("newPassword789");
            customerDAO.update(retrievedCustomer);

            // Retrieve again to verify update
            Customer updatedCustomer = customerDAO.findById(customerId);

            System.out.println("✓ Customer updated!");
            System.out.println("  New name: " + updatedCustomer.getFullName());
            System.out.println("  New password hash: " + updatedCustomer.getPasswordHash());
            System.out.println("  Name changed correctly? " + "Michael Johnson".equals(updatedCustomer.getFullName()));
            System.out.println("  Password changed correctly? " + "newPassword789".equals(updatedCustomer.getPasswordHash()));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test4_DeleteCustomer(CustomerDAO customerDAO) {
        System.out.println("--- Test 4: Delete Customer ---");
        try {
            // Create and save customer
            Customer customer = new Customer("Sarah Wilson", "sarah@example.com", "tempPassword");
            String customerId = customer.getId();
            customerDAO.save(customer);

            // Verify it exists
            Customer foundCustomer = customerDAO.findById(customerId);
            System.out.println("Customer exists before delete? " + (foundCustomer != null));

            // Delete customer
            customerDAO.delete(customerId);

            // Try to find it again
            Customer deletedCustomer = customerDAO.findById(customerId);

            System.out.println("✓ Delete operation completed!");
            System.out.println("  Customer exists after delete? " + (deletedCustomer != null));
            System.out.println("  Deletion successful? " + (deletedCustomer == null));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test5_FindNonExistentCustomer(CustomerDAO customerDAO) {
        System.out.println("--- Test 5: Find Non-existent Customer ---");
        try {
            String fakeId = "non-existent-id-12345";
            Customer customer = customerDAO.findById(fakeId);

            System.out.println("✓ Handled non-existent customer correctly!");
            System.out.println("  Result: " + (customer == null ? "null (correct)" : "found (incorrect)"));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test6_SaveNullCustomer(CustomerDAO customerDAO) {
        System.out.println("--- Test 6: Save Null Customer (Should Fail) ---");
        try {
            customerDAO.save(null);
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test7_UpdateCustomerNullId(CustomerDAO customerDAO) {
        System.out.println("--- Test 7: Update Customer with Null ID (Should Fail) ---");
        try {
            Customer customer = new Customer("Test User", "test@example.com", "password");
            customer.setId(null);
            customerDAO.update(customer);
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test8_DeleteWithNullId(CustomerDAO customerDAO) {
        System.out.println("--- Test 8: Delete with Null ID (Should Fail) ---");
        try {
            customerDAO.delete(null);
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception type: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test9_SaveMultipleCustomers(CustomerDAO customerDAO) {
        System.out.println("--- Test 9: Save Multiple Customers ---");
        try {
            Customer customer1 = new Customer("Alice Brown", "alice@example.com", "pass1");
            Customer customer2 = new Customer("Bob Green", "bob@example.com", "pass2");
            Customer customer3 = new Customer("Charlie Red", "charlie@example.com", "pass3");

            String id1 = customer1.getId();
            String id2 = customer2.getId();
            String id3 = customer3.getId();

            customerDAO.save(customer1);
            customerDAO.save(customer2);
            customerDAO.save(customer3);

            Customer found1 = customerDAO.findById(id1);
            Customer found2 = customerDAO.findById(id2);
            Customer found3 = customerDAO.findById(id3);

            System.out.println("✓ Multiple customers saved!");
            System.out.println("  Customer 1 found? " + (found1 != null));
            System.out.println("  Customer 2 found? " + (found2 != null));
            System.out.println("  Customer 3 found? " + (found3 != null));
            System.out.println("  All customers retrieved? " +
                    (found1 != null && found2 != null && found3 != null));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test10_VerifyIdPersistence(CustomerDAO customerDAO) {
        System.out.println("--- Test 10: Verify ID Persistence After Retrieval ---");
        try {
            // Create and save customer
            Customer customer = new Customer("David White", "david@example.com", "password123");
            String originalId = customer.getId();
            customerDAO.save(customer);

            // Retrieve customer
            Customer retrievedCustomer = customerDAO.findById(originalId);
            String retrievedId = retrievedCustomer.getId();

            System.out.println("  Original ID: " + originalId);
            System.out.println("  Retrieved ID: " + retrievedId);

            // Update the retrieved customer
            retrievedCustomer.setFullName("David White Jr.");
            customerDAO.update(retrievedCustomer);

            // Retrieve again
            Customer updatedCustomer = customerDAO.findById(originalId);

            System.out.println("✓ ID persistence verified!");
            System.out.println("  IDs match? " + originalId.equals(retrievedId));
            System.out.println("  Update used correct ID? " + (updatedCustomer != null));
            System.out.println("  Updated name: " + updatedCustomer.getFullName());
            System.out.println("  Name updated correctly? " +
                    "David White Jr.".equals(updatedCustomer.getFullName()));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }
}