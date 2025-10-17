package org.rmit.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class LogEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDateTime timestamp;
    private String staffId;
    private String action;

    public LogEntry(String staffId, String action) {
        this.staffId = staffId;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getStaffId() { return staffId; }
    public String getAction() { return action; }

    @Override
    public String toString() {
        return "LOGGED: " + timestamp + " | Staff=" + staffId + " | Action=" + action;
    }
}