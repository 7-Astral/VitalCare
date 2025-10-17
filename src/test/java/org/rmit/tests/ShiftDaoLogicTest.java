package org.rmit.tests;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import org.rmit.db.ShiftDAO;
import org.rmit.db.StaffDAO;
import org.rmit.model.Nurse;
import org.rmit.model.Shift;

import java.time.LocalDate;
import java.time.LocalTime;

public class ShiftDaoLogicTest {

    ShiftDAO shiftDAO;
    StaffDAO staffDAO;

    @BeforeEach
    void setup() throws Exception {
        TestUtils.resetDatabase();
        shiftDAO = new ShiftDAO();
        staffDAO = new StaffDAO();
        staffDAO.insert(new Nurse("N1","Nina","nina","pw"));
    }

    @Test
    void overlapsTrueWhenIntervalsIntersect() {
        LocalDate d = LocalDate.now();
        shiftDAO.insert("N1", new Shift(d, LocalTime.of(8,0), LocalTime.of(16,0)));
        assertTrue(shiftDAO.overlapsOnDate("N1", d, LocalTime.of(15,0), LocalTime.of(18,0)));
    }

    @Test
    void overlapsFalseWhenBackToBack() {
        LocalDate d = LocalDate.now();
        shiftDAO.insert("N1", new Shift(d, LocalTime.of(8,0), LocalTime.of(16,0)));
        assertFalse(shiftDAO.overlapsOnDate("N1", d, LocalTime.of(16,0), LocalTime.of(22,0)));
    }

    @Test
    void countOnDateMatchesInsertedShifts() {
        LocalDate d = LocalDate.now();
        shiftDAO.insert("N1", new Shift(d, LocalTime.of(8,0), LocalTime.of(12,0)));
        shiftDAO.insert("N1", new Shift(d, LocalTime.of(14,0), LocalTime.of(18,0)));
        assertEquals(2, shiftDAO.countOnDate("N1", d));
    }
}