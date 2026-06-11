package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.transaction.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Ledger extends BaseEntity{
    private final List<LedgerEntry> entries;
    public Ledger() {// constructor
        super();
        this.entries = new ArrayList<>();
    }
    public List<LedgerEntry> getEntries() {// return read only list of ledger entries
        return Collections.unmodifiableList(entries);
    }
    public void recordEntry(Transaction transaction) {// add ledger entry to ledger
        LedgerEntry entry = LedgerEntry.fromTransaction(transaction);
        this.entries.add(entry);
        touch();
    }}
