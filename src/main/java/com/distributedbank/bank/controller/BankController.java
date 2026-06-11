package com.distributedbank.bank.controller;
import com.distributedbank.bank.model.Bank;
import com.distributedbank.bank.service.BankService;
import java.util.Optional;
import java.util.List;

public class BankController {
    private final BankService bankService;
    public BankController(BankService bankService) {
        this.bankService = bankService;
    }
public Bank createBank(String bankIdentifier , String name){
    Bank bank = new Bank(bankIdentifier, name);
    bankService.getBankDAO().saveBank(bank);
    return bank;
}
public Optional<Bank> getBankByIdentifier(String bankIdentifier){
    return bankService.getBankDAO().findByBankIdentifier(bankIdentifier);
}
public List <Bank> getAllBanks(){
    return bankService.getBankDAO().findAllBanks();
}
public void createBranch(String bankIdentifier, String branchIdentifier) {
    bankService.createBranch(bankIdentifier, branchIdentifier);
}

}