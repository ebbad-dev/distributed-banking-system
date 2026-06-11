package com.distributedbank.transaction.controller;

import com.distributedbank.transaction.service.TransactionService;
import com.distributedbank.transaction.model.*;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.model.Account;
import com.distributedbank.common.Money;

public class TransactionController {

    private final TransactionService transactionService;

    // Corrected constructor: pass AccountDAO to TransactionService
    public TransactionController(AccountDAO accountDAO) {
        this.transactionService = new TransactionService(accountDAO);
    }
    public void transfer(Account sourceAccount, Account destinationAccount, Money amount, String destinationBankId) {
        Transaction transaction;

        if (destinationBankId == null || destinationBankId.isBlank()) {
            // Intra-bank
            transaction = new IntraBankTransaction(amount, sourceAccount, destinationAccount);
        } else {
            // Inter-bank
            transaction = new InterBankTransaction(amount, sourceAccount, destinationAccount, destinationBankId);
        }

        transactionService.initiateTransaction(transaction);
        transactionService.processTransaction(transaction);
    }

}
