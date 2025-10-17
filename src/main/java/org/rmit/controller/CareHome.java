package org.rmit.controller;

import org.rmit.db.*;
import org.rmit.exceptions.BedOccupiedException;
import org.rmit.exceptions.ComplianceException;
import org.rmit.exceptions.ShiftViolationException;
import org.rmit.exceptions.UnauthorizedActionException;
import org.rmit.model.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.rmit.db.AdministrationDAO;
import org.rmit.db.DatabaseManager;
import java.sql.*;
import org.rmit.ui.Session;

public class CareHome implements Serializable {
    private static final long serialVersionUID = 1L;
    private static CareHome instance;

    private final StaffDAO staffDAO = new StaffDAO();
    private final ResidentDAO residentDAO = new ResidentDAO();
    private final WardDAO wardDAO = new WardDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final BedDAO bedDAO = new BedDAO();
    private final ShiftDAO shiftDAO = new ShiftDAO();
    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAO();
    private final LogDAO logDAO = new LogDAO();

    private CareHome() { DatabaseManager.getInstance(); }

    public static synchronized CareHome getInstance() {
        if (instance == null) instance = new CareHome();
        return instance;
    }

    private void logAction(String staffId, String action) {
        LogEntry entry = new LogEntry(staffId, action);
        logDAO.insert(entry);
        System.out.println(entry);
    }

    public void showLogs() {
        System.out.println("\n--- CareHome Action Logs ---");
        for (LogEntry entry : logDAO.listAll()) System.out.println(entry);
    }

    public void addStaff(Staff staff) {
        if (staffDAO.existsById(staff.getStaffId()) || staffDAO.existsByUsername(staff.getUsername())) {
            logAction(staff.getStaffId(), "Attempted to add existing staff: " + staff.getName());
            return;
        }
        staffDAO.insert(staff);
        logAction(staff.getStaffId(), "Added staff: " + staff.getName());
    }

    public void modifyStaffPassword(String staffId, String newPassword, String byStaffId)
            throws UnauthorizedActionException {
        Staff modifier = staffDAO.get(byStaffId);
        if (modifier == null || !(modifier instanceof Manager)) {
            logAction(byStaffId, "Unauthorized attempt to modify password for staff " + staffId);
            throw new UnauthorizedActionException("Only Manager can modify staff details.");
        }
        Staff staff = staffDAO.get(staffId);
        if (staff == null) {
            logAction(byStaffId, "Attempted to modify password for non-existent staff " + staffId);
            return;
        }
        staffDAO.updatePassword(staffId, newPassword);
        logAction(byStaffId, "Modified password for staff: " + staff.getName());
    }

    public Staff getStaff(String staffId) { return staffDAO.get(staffId); }
    public List<Staff> listStaff() { return staffDAO.list(); }

    public void addWard(Ward ward) {
        if (!wardDAO.exists(ward.getWardId())) {
            wardDAO.insert(ward.getWardId());
            logAction("SYSTEM", "Added ward " + ward.getWardId());
        } else {
            logAction("SYSTEM", "Ward " + ward.getWardId() + " already exists");
        }
    }

    public void addRoomToWard(String wardId, Room room) {
        if (!wardDAO.exists(wardId)) {
            throw new IllegalArgumentException("Ward " + wardId + " does not exist.");
        }
        if (roomDAO.exists(room.getRoomId())) {
            logAction("SYSTEM", "Room " + room.getRoomId() + " already exists in ward " + wardId);
            return;
        }
        roomDAO.insert(room.getRoomId(), wardId);
        logAction("SYSTEM", "Added " + room + " to " + wardId);
        for (Bed b : room.getBeds()) {
            bedDAO.insert(b.getBedId(), wardId, room.getRoomId());
        }
    }

    public void addBedToRoom(String wardId, String roomId, int numberOfBeds) {
        if (!wardDAO.exists(wardId)) {
            throw new IllegalArgumentException("Ward " + wardId + " does not exist.");
        }
        if (!roomDAO.exists(roomId)) {
            throw new IllegalArgumentException("Room " + roomId + " does not exist.");
        }
        String roomWard = roomDAO.getWardIdForRoom(roomId);
        if (!wardId.equals(roomWard)) {
            throw new IllegalArgumentException("Room " + roomId + " is not in ward " + wardId);
        }


        List<String> existing = bedDAO.listByRoom(roomId);
        int maxIdx = 0;
        for (String id : existing) {
            int dash = id.lastIndexOf("-B");
            if (dash >= 0) {
                try { maxIdx = Math.max(maxIdx, Integer.parseInt(id.substring(dash + 2))); }
                catch (NumberFormatException ignored) {}
            }
        }

        for (int i = 1; i <= numberOfBeds; i++) {
            String bedId = roomId + "-B" + (maxIdx + i);
            bedDAO.insert(bedId, wardId, roomId);
            logAction("SYSTEM", "Added bed " + bedId + " to room " + roomId);
        }
    }

    private boolean bedExists(String bedId) { return bedDAO.exists(bedId); }

    public void addResident(Resident resident, String bedId, String byStaffId) throws BedOccupiedException, UnauthorizedActionException{
//        requireRosteredNow(byStaffId);
        if (!bedExists(bedId)) {
            logAction(byStaffId, "Attempted to add resident " + resident.getName() + " to non-existent bed " + bedId);
            System.out.println("Bed " + bedId + " does not exist!");
            return;
        }
        String occ = bedDAO.getOccupant(bedId);
        if (occ != null) {
            logAction(byStaffId, "Failed to add resident " + resident.getName() + " to occupied bed " + bedId);
            throw new BedOccupiedException("Bed " + bedId + " is already occupied.");
        }

        if (residentDAO.exists(resident.getResidentId())) {
            logAction(byStaffId, "Attempted to add duplicate resident ID " + resident.getResidentId());
            throw new IllegalArgumentException("Resident ID already exists: " + resident.getResidentId());
        }
        String currentBedForThisResident = bedDAO.findBedOfResident(resident.getResidentId());
        if (currentBedForThisResident != null) {
            logAction(byStaffId, "Resident ID " + resident.getResidentId() + " already assigned to bed " + currentBedForThisResident);
            throw new IllegalStateException("Resident already assigned to bed " + currentBedForThisResident);
        }

        Connection cx = DatabaseManager.getInstance().getConnection();
        boolean prevAuto = true;
        try {
            prevAuto = cx.getAutoCommit();
            cx.setAutoCommit(false);

            residentDAO.insert(resident);
            bedDAO.setOccupant(bedId, resident.getResidentId());

            cx.commit();
            logAction(byStaffId, "Added resident " + resident.getName() + " to bed " + bedId);
        } catch (Exception e) {
            try { cx.rollback(); } catch (SQLException ignore) {}
            throw new RuntimeException("Failed to add resident: " + e.getMessage(), e);
        } finally {
            try { cx.setAutoCommit(prevAuto); } catch (SQLException ignore) {}
        }
    }

    public Resident getResident(String residentId) { return residentDAO.get(residentId); }
    public List<Resident> listResidents() { return residentDAO.list(); }

    public void moveResident(String residentId, String targetBedId, String byStaffId)
            throws UnauthorizedActionException, BedOccupiedException {
        Staff staff = staffDAO.get(byStaffId);
        if (!(staff instanceof Nurse)) {
            logAction(byStaffId, "Unauthorized attempt to move resident " + residentId);
            throw new UnauthorizedActionException("Only a Nurse can move residents.");
        }
        requireRosteredNow(byStaffId);
        if (staff == null || !(staff instanceof Nurse)) {
            logAction(byStaffId, "Unauthorized attempt to move resident " + residentId);
            throw new UnauthorizedActionException("Only a Nurse can move residents.");
        }
        Resident resident = residentDAO.get(residentId);
        if (resident == null) {
            logAction(byStaffId, "Attempted to move non-existent resident " + residentId);
            System.out.println("Resident not found: " + residentId);
            return;
        }
        if (!bedExists(targetBedId)) {
            logAction(byStaffId, "Attempted to move resident " + residentId + " to non-existent bed " + targetBedId);
            System.out.println("Bed not found: " + targetBedId);
            return;
        }
        if (bedDAO.getOccupant(targetBedId) != null) {
            logAction(byStaffId, "Failed to move resident " + residentId + " to occupied bed " + targetBedId);
            throw new BedOccupiedException("Target bed " + targetBedId + " is already occupied.");
        }

        String currentBed = bedDAO.findBedOfResident(residentId);
        try {
            if (currentBed != null) bedDAO.setOccupant(currentBed, null);
            bedDAO.setOccupant(targetBedId, residentId);
            logAction(byStaffId, "Moved resident " + resident.getName() + " to bed " + targetBedId);
        } catch (SQLException e) {
            throw new RuntimeException("Database error while moving resident: " + e.getMessage(), e);
        }
    }

    public void attachPrescription(String residentId, Prescription prescription, String staffId)
            throws UnauthorizedActionException {
        Staff staff = staffDAO.get(staffId);
        if (!(staff instanceof Doctor)) {
            logAction(staffId, "Unauthorized attempt to attach prescription for resident " + residentId);
            throw new UnauthorizedActionException("Only a Doctor can attach prescriptions.");
        }
        requireRosteredNow(staffId);
        if (staff == null) {
            logAction(staffId, "Attempted to attach prescription to non-existent staff.");
            System.out.println("Staff not found: " + staffId);
            return;
        }
        if (!(staff instanceof Doctor)) {
            logAction(staffId, "Unauthorized attempt to attach prescription for resident " + residentId);
            throw new UnauthorizedActionException(staff.getName() + " is not authorized to attach prescriptions.");
        }
        if (residentDAO.get(residentId) == null) {
            logAction(staffId, "Attempted to attach prescription to non-existent resident " + residentId);
            System.out.println("Resident not found: " + residentId);
            return;
        }
        prescriptionDAO.insertPrescription(prescription.getPrescriptionId(), residentId, prescription.getDoctorId());
        for (MedicineEntry m : prescription.getMedicines()) {
            prescriptionDAO.addMedicine(prescription.getPrescriptionId(), m);
        }
        System.out.print("s5");
        logAction(staffId, "Attached prescription " + prescription.getPrescriptionId() + " to resident " + residentId);
    }

    public void updatePrescription(String residentId, String prescriptionId, MedicineEntry newMedicine, String byStaffId)
            throws UnauthorizedActionException {
        Staff staff = staffDAO.get(byStaffId);
        if (!(staff instanceof Doctor)) throw new UnauthorizedActionException("Only a Doctor can update prescriptions.");
        requireRosteredNow(byStaffId);
        if (staff == null || !(staff instanceof Doctor)) {
            logAction(byStaffId, "Unauthorized attempt to update prescription " + prescriptionId);
            throw new UnauthorizedActionException("Only a Doctor can update prescriptions.");
        }
        if (residentDAO.get(residentId) == null) {
            logAction(byStaffId, "Attempted to update prescription for non-existent resident " + residentId);
            System.out.println("Resident not found: " + residentId);
            return;
        }
        if (prescriptionDAO.get(prescriptionId) == null) {
            logAction(byStaffId, "Prescription " + prescriptionId + " not found for resident " + residentId);
            System.out.println("Prescription not found: " + prescriptionId);
            return;
        }
        prescriptionDAO.addMedicine(prescriptionId, newMedicine);
        logAction(byStaffId, "Updated prescription " + prescriptionId + " for resident " + residentId
                + " with medicine " + newMedicine.getMedicineName());
    }

    public void allocateShift(String staffId, Shift shift, String byStaffId)
            throws UnauthorizedActionException, ShiftViolationException {
        Staff manager = staffDAO.get(byStaffId);
        if (!(manager instanceof Manager)) {
            logAction(byStaffId, "Unauthorized attempt to allocate shift for " + staffId);
            throw new UnauthorizedActionException("Only a Manager can allocate shifts.");
        }

        Staff staff = staffDAO.get(staffId);
        if (staff == null) {
            logAction(byStaffId, "Attempted to allocate shift to non-existent staff " + staffId);
            System.out.println("Staff not found: " + staffId);
            return;
        }

        if (shift.getDurationHours() <= 0 || shift.getDurationHours() > 8)
            throw new ShiftViolationException("Shift must be >0h and ≤8h.");

        if (staff instanceof Nurse && !(shift.matches(8,16) || shift.matches(14,22)))
            throw new ShiftViolationException("Nurse shifts must be either 08:00–16:00 or 14:00–22:00");

        if (shiftDAO.overlapsOnDate(staffId, shift.getDate(), shift.getStartTime(), shift.getEndTime()))
            throw new ShiftViolationException("Shift overlaps with an existing shift on " + shift.getDate());

        long count = shiftDAO.countOnDate(staffId, shift.getDate());
        if (count >= 2)
            throw new ShiftViolationException("Cannot assign more than 2 shifts on " + shift.getDate());

        int hoursSoFar = shiftDAO.totalHoursOnDate(staffId, shift.getDate());
        if (hoursSoFar + shift.getDurationHours() > 8)
            throw new ShiftViolationException("Total hours would exceed 8 on " + shift.getDate());

        shiftDAO.insert(staffId, shift);
        logAction(byStaffId, "Allocated shift for " + staff.getName() + " " + shift);
    }

    public void modifyShift(String staffId, Shift oldShift, Shift newShift, String managerId)
            throws UnauthorizedActionException, ShiftViolationException {
        Staff manager = staffDAO.get(managerId);
        if (!(manager instanceof Manager))
            throw new UnauthorizedActionException("Only managers can modify shifts.");

        Staff staff = staffDAO.get(staffId);
        if (staff == null) throw new IllegalArgumentException("Staff with ID " + staffId + " not found.");

        boolean removed = shiftDAO.remove(staffId, oldShift);
        if (!removed) throw new IllegalArgumentException("Old shift not found for staff " + staffId);

        try {
            allocateShift(staffId, newShift, managerId);
            logAction(managerId, "Modified shift for " + staff.getName() + " from " + oldShift + " to " + newShift);
        } catch (Exception e) {
            shiftDAO.insert(staffId, oldShift);
            throw e;
        }
    }

    public void checkResidentDetails(String bedId, String byStaffId) throws UnauthorizedActionException {
        Staff staff = staffDAO.get(byStaffId);
        if (staff == null || !(staff instanceof Doctor || staff instanceof Nurse)) {
            throw new UnauthorizedActionException("Only medical staff (Doctor/Nurse) can check resident details.");
        }
        if (!bedExists(bedId)) {
            System.out.println("Bed not found: " + bedId);
            return;
        }
        String occ = bedDAO.getOccupant(bedId);
        if (occ == null) {
            System.out.println("Bed " + bedId + " is empty.");
            return;
        }
        Resident res = residentDAO.get(occ);
        System.out.println("Resident Details: " + res);
        logAction(byStaffId, "Checked resident details in bed " + bedId + " (" + res.getName() + ")");
    }

    public void cancelShift(String staffId, Shift shift, String managerId)
            throws UnauthorizedActionException {
        Staff manager = staffDAO.get(managerId);
        if (!(manager instanceof Manager))
            throw new UnauthorizedActionException("Only managers can cancel shifts.");

        if (shiftDAO.remove(staffId, shift)) {
            logAction(managerId, "Canceled shift for " + staffId + " " + shift);
        } else {
            System.out.println("Shift not found to cancel.");
        }
    }

    public void swapShifts(String staffA, String staffB, Shift shiftToGiveB, Shift shiftToGiveA, String managerId)
            throws UnauthorizedActionException, ShiftViolationException {
        Staff manager = staffDAO.get(managerId);
        if (!(manager instanceof Manager))
            throw new UnauthorizedActionException("Only managers can swap shifts.");

        boolean removedA = shiftDAO.remove(staffA, shiftToGiveB);
        boolean removedB = shiftDAO.remove(staffB, shiftToGiveA);
        if (!removedA || !removedB) {
            if (removedA) shiftDAO.insert(staffA, shiftToGiveB);
            if (removedB) shiftDAO.insert(staffB, shiftToGiveA);
            throw new IllegalArgumentException("One or both shifts not found to swap.");
        }
        try {
            allocateShift(staffA, shiftToGiveA, managerId);
            allocateShift(staffB, shiftToGiveB, managerId);
            logAction(managerId, "Swapped shifts between " + staffA + " and " + staffB
                    + " [" + shiftToGiveB + " ↔ " + shiftToGiveA + "]");
        } catch (Exception e) {
            shiftDAO.insert(staffA, shiftToGiveB);
            shiftDAO.insert(staffB, shiftToGiveA);
            throw e;
        }
    }

    public List<Shift> listShifts(String staffId) {
        return shiftDAO.listForStaff(staffId);
    }

    public List<Shift> listShiftsOnDate(String staffId, LocalDate date) {
        return shiftDAO.listForStaffOnDate(staffId, date);
    }

    public void checkCompliance() throws ComplianceException {
        Set<LocalDate> allDates = new HashSet<>();
        Map<String, List<Shift>> shiftsByStaff = new HashMap<>();
        for (Staff s : staffDAO.list()) {
            var shifts = shiftDAO.listForStaff(s.getStaffId());
            shiftsByStaff.put(s.getStaffId(), shifts);
            for (Shift sh : shifts) allDates.add(sh.getDate());
        }
        if (allDates.isEmpty()) {
            throw new ComplianceException("No shifts scheduled for any staff. Compliance cannot pass.");
        }
        for (LocalDate day : allDates) {
            boolean nurseMorningCovered = false;
            boolean nurseEveningCovered = false;
            boolean doctorPresent = false;


            Map<String, Integer> nurseHoursToday = new HashMap<>();

            for (Staff s : staffDAO.list()) {
                var shifts = shiftsByStaff.getOrDefault(s.getStaffId(), List.of());
                for (Shift sh : shifts) {
                    if (!sh.getDate().equals(day)) continue;

                    int hours = sh.getDurationHours();
                    if (hours <= 0) {
                        throw new ComplianceException("Zero/negative-length shift: " + sh);
                    }

                    if (s instanceof Nurse) {
                        boolean isMorning = sh.matches(8,16);
                        boolean isEvening = sh.matches(14,22);
                        if (!(isMorning || isEvening)) {
                            throw new ComplianceException("Invalid nurse shift: " + sh);
                        }
                        int total = nurseHoursToday.getOrDefault(s.getStaffId(), 0) + hours;
                        if (total > 8) {
                            throw new ComplianceException("Nurse " + s.getName() +
                                    " exceeds 8 hours on " + day);
                        }
                        nurseHoursToday.put(s.getStaffId(), total);

                        if (isMorning) nurseMorningCovered = true;
                        if (isEvening) nurseEveningCovered = true;
                    } else if (s instanceof Doctor) {
                        if (hours >= 1) doctorPresent = true;
                    }
                }
            }

            if (!nurseMorningCovered) {
                throw new ComplianceException("No nurse coverage for 08:00–16:00 on " + day);
            }
            if (!nurseEveningCovered) {
                throw new ComplianceException("No nurse coverage for 14:00–22:00 on " + day);
            }
            if (!doctorPresent) {
                throw new ComplianceException("No doctor (≥1h) assigned on " + day);
            }
        }
    }

    public void autoAssignWeeklyCoverage(
            LocalDate weekStart,
            List<String> nurseIds,
            List<String> doctorIds,
            String managerId
    ) throws UnauthorizedActionException, ShiftViolationException {
        if (!(staffDAO.get(managerId) instanceof Manager)) {
            throw new UnauthorizedActionException("Only managers can auto-assign.");
        }
        if (nurseIds.isEmpty() || doctorIds.isEmpty()) {
            throw new IllegalArgumentException("Need at least 1 nurse and 1 doctor.");
        }
        int nIdx = 0, dIdx = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);

            String n1 = nurseIds.get(nIdx % nurseIds.size()); nIdx++;
            String n2 = nurseIds.get(nIdx % nurseIds.size()); nIdx++;
            allocateShift(n1, new Shift(day, java.time.LocalTime.of(8,0),  java.time.LocalTime.of(16,0)), managerId);
            allocateShift(n2, new Shift(day, java.time.LocalTime.of(14,0), java.time.LocalTime.of(22,0)), managerId);

            String d = doctorIds.get(dIdx % doctorIds.size()); dIdx++;
            allocateShift(d, new Shift(day, java.time.LocalTime.of(12,0),  java.time.LocalTime.of(13,0)), managerId);
        }
    }

    public StaffDAO getStaffDAO() {
        return staffDAO;
    }

    public java.util.List<org.rmit.model.LogEntry> listLogs() { return logDAO.listAll(); }

    public java.util.List<String> getAllNurseIds() {
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (org.rmit.model.Staff s : listStaff()) if (s instanceof org.rmit.model.Nurse) ids.add(s.getStaffId());
        return ids;
    }
    public java.util.List<String> getAllDoctorIds() {
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (org.rmit.model.Staff s : listStaff()) if (s instanceof org.rmit.model.Doctor) ids.add(s.getStaffId());
        return ids;
    }

    public java.util.List<String> listFreeBeds() { return bedDAO.listFreeBeds(); }

    public List<Ward> listWards() {
        List<Ward> wards = new ArrayList<>();
        for (String wid : wardDAO.list()) {
            wards.add(assembleWard(wid));
        }
        return wards;
    }

    public Ward getWard(String wardId) {
        if (!wardDAO.exists(wardId)) return null;
        return assembleWard(wardId);
    }

    public Room getRoom(String wardId, String roomId) {
        if (!wardDAO.exists(wardId) || !roomDAO.exists(roomId)) return null;
        String wardOfRoom = roomDAO.getWardIdForRoom(roomId);
        if (!wardId.equals(wardOfRoom)) return null;

        Room room = new Room(roomId, 0);
        room.getBeds().clear();
        for (String bedId : bedDAO.listByRoom(roomId)) {
            Bed bed = new Bed(bedId, roomId);
            String occId = bedDAO.getOccupant(bedId);
            if (occId != null) {
                Resident res = residentDAO.get(occId);
                if (res != null) {
                    try { bed.assignResident(res); } catch (Exception ignored) {}
                }
            }
            room.addBed(bed);
        }
        return room;
    }
    private Ward assembleWard(String wardId) {
        Ward w = new Ward(wardId);
        for (String rid : roomDAO.listByWard(wardId)) {
            Room room = new Room(rid, 0);
            room.getBeds().clear();
            for (String bid : bedDAO.listByRoom(rid)) {
                Bed bed = new Bed(bid, rid);
                String occId = bedDAO.getOccupant(bid);
                if (occId != null) {
                    Resident res = residentDAO.get(occId);
                    if (res != null) {
                        try { bed.assignResident(res); } catch (Exception ignored) {}
                    }
                }
                room.addBed(bed);
            }
            w.addRoom(room);
        }
        return w;
    }
    public Bed findBed(String bedId) {
        if (!bedDAO.exists(bedId)) return null;
        String roomId = bedId.substring(0, bedId.lastIndexOf("-B"));
        Bed bed = new Bed(bedId, roomId);
        String occId = bedDAO.getOccupant(bedId);
        if (occId != null) {
            Resident res = residentDAO.get(occId);
            if (res != null) {
                try { bed.assignResident(res); } catch (Exception ignored) {}
            }
        }
        return bed;
    }
    public org.rmit.model.Resident getResidentForBed(String bedId) {
        String rid = bedDAO.getOccupant(bedId);
        return (rid == null) ? null : residentDAO.get(rid);
    }
    public java.util.List<String> listWardIds() {
        return wardDAO.listIds();
    }
    public java.util.List<String> listRoomsInWard(String wardId) {
        return roomDAO.listRoomsForWard(wardId);
    }
    public java.util.List<String> listBedsInRoom(String roomId) {
        return bedDAO.listByRoom(roomId);
    }
    public java.util.List<org.rmit.model.Prescription> getPrescriptionsForResident(String residentId) {
        return prescriptionDAO.listForResident(residentId);
    }
    public void requireRosteredNow(String staffId) throws org.rmit.exceptions.UnauthorizedActionException {
        var nowDT = java.time.LocalDateTime.now();
        var today = nowDT.toLocalDate();
        var now   = nowDT.toLocalTime();

        boolean rostered = shiftDAO.listForStaffOnDate(staffId, today).stream()
                .anyMatch(sh -> !now.isBefore(sh.getStartTime()) && !now.isAfter(sh.getEndTime())); // inclusive

        if (!rostered) {
            logAction(staffId, "Attempted action while not rostered.");
            throw new org.rmit.exceptions.UnauthorizedActionException("Staff " + staffId + " is not rostered right now.");
        }
    }

    public java.util.List<AdministrationDAO.Row> listAdministrationsForResident(String residentId) {
        try { return new AdministrationDAO().listForResident(residentId, 100); }
        catch (Exception e) { e.printStackTrace(); return java.util.List.of(); }
    }
    public void administerMedicine(String residentId,
                                   String prescriptionId,
                                   String medicineName,
                                   String byStaffId)
            throws UnauthorizedActionException, java.sql.SQLException {

        Staff staff = staffDAO.get(byStaffId);
        boolean allowed = (staff instanceof Nurse) || (staff instanceof Doctor);
        if (staff == null || !allowed) {
            logAction(byStaffId, "Unauthorized attempt to administer medicine " + medicineName +
                    " to resident " + residentId);
            throw new UnauthorizedActionException("Only a Nurse or Doctor can administer medicine.");
        }

        requireRosteredNow(byStaffId);

        if (residentDAO.get(residentId) == null) {
            logAction(byStaffId, "Attempted to administer medicine to non-existent resident " + residentId);
            System.out.println("Resident not found: " + residentId);
            return;
        }

        Prescription p = prescriptionDAO.get(prescriptionId);
        if (p == null) {
            logAction(byStaffId, "Prescription " + prescriptionId + " not found for resident " + residentId);
            System.out.println("Prescription not found: " + prescriptionId);
            return;
        }
        Connection c = DatabaseManager.getInstance().getConnection();

        try (
             var ps = c.prepareStatement("SELECT resident_id FROM prescriptions WHERE prescription_id=?")) {
            ps.setString(1, prescriptionId);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbResidentId = rs.getString("resident_id");
                    if (!residentId.equalsIgnoreCase(dbResidentId)) {
                        logAction(byStaffId, "Prescription " + prescriptionId +
                                " does not belong to resident " + residentId);
                        System.out.println("Prescription does not belong to resident " + residentId);
                        return;
                    }
                } else {
                    logAction(byStaffId, "Prescription " + prescriptionId + " not found for resident " + residentId);
                    System.out.println("Prescription not found: " + prescriptionId);
                    return;
                }
            }
        }

        MedicineEntry med = p.getMedicines().stream()
                .filter(m -> m.getMedicineName().equalsIgnoreCase(medicineName))
                .findFirst()
                .orElse(null);

        String dose = (med != null) ? med.getDose() : null;

        if (dose == null) {
            try (
                 var ps = c.prepareStatement("""
                     SELECT dose FROM medicines
                     WHERE prescription_id=? AND LOWER(medicine_name)=LOWER(?)
                 """)) {
                ps.setString(1, prescriptionId);
                ps.setString(2, medicineName);
                try (var rs = ps.executeQuery()) {
                    if (rs.next()) dose = rs.getString(1);
                }
            }
        }

        if (dose == null) {
            logAction(byStaffId, "Medicine " + medicineName + " not found in prescription " + prescriptionId +
                    " for resident " + residentId);
            System.out.println("Medicine " + medicineName + " not found in prescription " + prescriptionId);
            return;
        }

        new org.rmit.db.AdministrationDAO()
                .record(prescriptionId, residentId, byStaffId, medicineName, dose, null);

        String logMsg = String.format(
                "Administered medicine %s (%s) to resident %s by %s at %s [Rx=%s]",
                medicineName, dose, residentId, byStaffId, java.time.LocalDateTime.now(), prescriptionId
        );
        logAction(byStaffId, logMsg);
        System.out.println(logMsg);
    }

}
