package org.rmit.util;
import java.time.LocalDateTime;

public class ActionLog {
    private String staffId;
    private String action;
    private LocalDateTime timestamp;

    public ActionLog(String staffId, String action) {
        this.staffId = staffId;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return timestamp + " | Staff=" + staffId + " | Action=" + action;
    }
}