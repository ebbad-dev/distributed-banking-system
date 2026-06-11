package com.distributedbank.bank.service;

import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.bank.dao.BankDAO;
import com.distributedbank.bank.dao.BranchDAO;
import com.distributedbank.bank.dao.LedgerEntryDAO;
import com.distributedbank.bank.model.*;
import com.distributedbank.account.model.Account;
import com.distributedbank.transaction.model.Transaction;

public class BankService {

    private final BankDAO bankDAO;
    private final BranchDAO branchDAO;
    private final LedgerEntryDAO ledgerEntryDAO;
    private final Ledger ledger;
    private final AccountDAO accountDAO;

    public BankService() {
    this.bankDAO = new BankDAO();
    this.branchDAO = new BranchDAO();
    this.ledgerEntryDAO = new LedgerEntryDAO();
    this.ledger = new Ledger();
    CustomerDAO customerDAO = new CustomerDAO();  // create customerDAO
    this.accountDAO = new AccountDAO(customerDAO);} // pass it to AccountDAO
        
    public BankDAO getBankDAO() { return bankDAO; }
    public BranchDAO getBranchDAO() { return branchDAO; }
    public AccountDAO getAccountDAO() { return accountDAO; }
    public Ledger getLedger() { return ledger; }   
    /**
     * Create a new account in the specified bank branch.
     * Automatically loads branch from DB if not present in Bank object.
     */
    public void createAccount(String bankId, String branchId, Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        // Load Bank from DB
        Bank bank = bankDAO.findByBankIdentifier(bankId)
                .orElseThrow(() -> new IllegalArgumentException("Bank with ID " + bankId + " does not exist"));

        // Try to get branch from Bank object
        Branch branch = bank.getBranchById(branchId);

        // If branch is not in memory, load it from DB
        if (branch == null) {
            branch = branchDAO.findById(branchId)
                    .orElseThrow(() -> new IllegalArgumentException("Branch with ID " + branchId + " does not exist"));
            // Attach to Bank's branch list
            bank.createBranch(branch);
        }

        // Add account to branch and save to DB
        branch.addAccount(account);
        accountDAO.save(account, branch.getId());
    }

    public void processTransaction(String bankId, Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        Bank bank = bankDAO.findByBankIdentifier(bankId)
                .orElseThrow(() -> new IllegalArgumentException("Bank with ID " + bankId + " does not exist"));

        bank.initiateTransaction(transaction);
        ledger.recordEntry(transaction);
        ledgerEntryDAO.save(LedgerEntry.fromTransaction(transaction));
    }

    public Account getAccount(String bankId, String branchId, String accountId) {
        // Optionally, validate bankId & branchId
        return accountDAO.findById(accountId);
    }
    public void createBranch(String bankIdentifier, String branchIdentifier) {

    if (branchIdentifier == null || branchIdentifier.isBlank()) {
        throw new IllegalArgumentException("Branch identifier cannot be empty");
    }

    Bank bank = bankDAO.findByBankIdentifier(bankIdentifier)
            .orElseThrow(() ->
                    new IllegalArgumentException("Bank not found: " + bankIdentifier));

    Branch branch = new Branch(branchIdentifier);

    // attach branch to bank (in-memory consistency)
    bank.createBranch(branch);

    // persist branch
    branchDAO.saveBranch(branch, bank.getId());
}

}
