package com.distributedbank.bank.service;

import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.bank.model.*;
import com.distributedbank.common.Money;

public class BankServiceTest {

    public static void main(String[] args) {
        try {
            // 1️⃣ Initialize BankService
            BankService bankService = new BankService();

            // 2️⃣ Create and save Bank
            Bank bank = new Bank("B001", "Test Bank");
            bankService.getBankDAO().saveBank(bank);// make sure save() is implemented in BankDAO

            // 3️⃣ Create and save Branch
            Branch branch = new Branch("BR001");
            bankService.getBranchDAO().saveBranch(branch, bank.getId()); // make sure saveBranch() implemented
            bank.createBranch(branch); // attach branch to bank in memory

            // 4️⃣ Create and save Customer
            Customer customer = new Customer("John Doe", "john@example.com", "password123");
            bankService.getAccountDAO().getCustomerDAO().save(customer);

            // 5️⃣ Create Account and assign to customer
            SavingsAccount account = new SavingsAccount(new Money(1000, "USD"), AccountState.ACTIVE, 0.05);
            account.setCustomer(customer);

            // 6️⃣ Create account in bank/branch
            bankService.createAccount("B001", "BR001", account);

            // ✅ Print success
            System.out.println("Bank, branch, customer, and account created successfully.");
            System.out.println("Account ID: " + account.getId());
            System.out.println("Customer ID: " + customer.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
