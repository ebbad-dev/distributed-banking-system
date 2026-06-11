package com.distributedbank.audit.controller;

import com.distributedbank.audit.model.AuditLog;
import com.distributedbank.audit.service.AuditService;
import java.util.List;
import java.util.stream.Collectors;

public class AuditController {

    public List<AuditLog> getAllLogs() {
        return AuditService.getAllLogs();
    }

    public List<AuditLog> getLogsByType(String type) {
        List<AuditLog> allLogs = AuditService.getAllLogs();
        if (type == null || type.equalsIgnoreCase("ALL")) {
            return allLogs;
        }
        return allLogs.stream()
                .filter(log -> log.getClass().getSimpleName().toUpperCase().contains(type))
                .collect(Collectors.toList());
    }

    public void reportSystemFailure(String failureType, String message) {
        AuditService.logSystemFailure(failureType, message);
    }
}
