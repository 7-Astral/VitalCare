package org.rmit.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Shift implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public Shift(LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDate getDate() { return date; }

    public boolean covers(LocalDateTime dateTime) {
        return dateTime.toLocalDate().equals(date) &&
                !dateTime.toLocalTime().isBefore(startTime) &&
                !dateTime.toLocalTime().isAfter(endTime);
    }

    @Override
    public String toString() {
        return date + " [" + startTime + " - " + endTime + "]";
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean matches(int startHour, int endHour) {
        return this.startTime.equals(LocalTime.of(startHour,0)) &&
                this.endTime.equals(LocalTime.of(endHour,0));
    }

    public int getDurationHours() {
        return (int) java.time.Duration.between(startTime, endTime).toHours();
    }
}