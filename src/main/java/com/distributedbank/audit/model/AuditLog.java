package com.distributedbank.audit.model;

import com.distributedbank.common.BaseEntity;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public abstract class AuditLog extends BaseEntity {

    private final String message;

    public AuditLog(String message) {
        super(); 
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getLogId() {
        return getId();
    }

    public Date getTimestamp() {
        return Date.from(getCreatedAt().atZone(ZoneId.systemDefault()).toInstant());
    }
}
