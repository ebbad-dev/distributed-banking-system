package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.transaction.model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Bank extends BaseEntity {
    private final String bankId;
    private final String name;
    private final List<Branch> branches;

       // Constructor for creating a new Bank (auto-generate id and timestamps)
    public Bank(String bankId, String name) {
        super(UUID.randomUUID().toString(), LocalDateTime.now(), LocalDateTime.now());
        this.bankId = bankId;
        this.name = name;
        this.branches = new ArrayList<>();
    }
   
    // Constructor for loading Bank from DB (all fields provided)
    public Bank(String id, String bankId, String name, LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.bankId = bankId;
        this.name = name;
        this.branches = new ArrayList<>();
    }
    public String getBankId() {//getter
        return bankId;
    }

    public String getName() {//getter
        return name;
    }

    public Branch getBranchById(String branchId) {// search branch by id
        return branches.stream()
                .filter(branch -> branch.getBranchId().equals(branchId))
                .findFirst()
                .orElse(null);
    }
    public void createBranch(Branch branch) {//add branch to branch list.
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        this.branches.add(branch);
        touch();
    }
    public void initiateTransaction(Transaction transaction) {// initiate transaction
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        try {
        transaction.execute();
    } catch (Exception e) {
        // Handle the exception (log it, rethrow as runtime, etc.)
        System.err.println("Transaction failed: " + e.getMessage());
        // optionally, you can rethrow as unchecked if needed:
        // throw new RuntimeException(e);
    }
        touch();
    }
   
}
