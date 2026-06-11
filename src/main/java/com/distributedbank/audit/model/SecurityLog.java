package com.distributedbank.audit.model;

public class SecurityLog extends AuditLog {

    private final String userId;
    private final String eventType;

    public SecurityLog(String message, String userId, String eventType) {
        super(message);
        this.userId = userId;
        this.eventType = eventType;
    }

    public String getUserId() {
        return userId;
    }

    public String getEventType() {
        return eventType;
    }

    @Override
    public String toString() {
        return String.format("[Security Log] %s | User: %s | Event: %s", getMessage(), userId, eventType);
    }
}
