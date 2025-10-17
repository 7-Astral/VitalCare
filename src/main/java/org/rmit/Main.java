package org.rmit;

import org.rmit.controller.CareHome;
import org.rmit.model.*;
import org.rmit.util.DataInitializer;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CareHome careHome = CareHome.getInstance();
        Scanner sc = new Scanner(System.in);

        DataInitializer.seedIfEmpty(careHome);

        boolean running = true;
        while(running) {
            System.out.println("\n--- CareHome Demo ---");
            System.out.println("1. Add Resident");
            System.out.println("2. Add Staff");
            System.out.println("3. Allocate Shift");
            System.out.println("4. Move Resident");
            System.out.println("5. Attach Prescription");
            System.out.println("6. Update Prescription");
            System.out.println("7. Administer Medicine");
            System.out.println("8. Show Logs");
            System.out.println("9. Modify Staff Password");
            System.out.println("10. Check Resident Details");
            System.out.println("11. Modify Shift");
            System.out.println("12. Compliance Check");
            System.out.println("13. Exit");
            System.out.println("14. List Shifts (per staff)");
            System.out.println("15. Cancel Shift");
            System.out.println("16. Swap Shifts");
            System.out.println("17. Auto-rostering for weeks");
            System.out.print("Choose option: ");

            int choice = Integer.parseInt(sc.nextLine());

            try {
                switch(choice) {
                    case 1 -> {
                        System.out.print("Resident ID: "); String rId = sc.nextLine();
                        System.out.print("Name: "); String rName = sc.nextLine();
                        System.out.print("Age: "); int age = Integer.parseInt(sc.nextLine());
                        System.out.print("Gender (M/F): "); String gender = sc.nextLine();
                        System.out.print("Bed ID (e.g., W1-R2-B1): "); String bedId = sc.nextLine();
                        System.out.print("Staff ID adding resident: "); String sId = sc.nextLine();
                        Resident res = new Resident(rId,rName,age,gender);
                        careHome.addResident(res, bedId, sId);
                    }
                    case 2 -> {
                        System.out.print("Role (doctor/nurse/manager): "); String role = sc.nextLine();
                        System.out.print("Staff ID: "); String staffId = sc.nextLine();
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Username: "); String username = sc.nextLine();
                        System.out.print("Password: "); String password = sc.nextLine();
                        Staff staff = switch(role.toLowerCase()) {
                            case "doctor" -> new Doctor(staffId, name, username, password);
                            case "nurse"  -> new Nurse(staffId, name, username, password);
                            case "manager"-> new Manager(staffId, name, username, password);
                            default -> throw new IllegalArgumentException("Unknown role: " + role);
                        };
                        careHome.addStaff(staff);
                    }
                    case 3 -> {
                        System.out.print("Staff ID: "); String stId = sc.nextLine();
                        System.out.print("Shift Date (YYYY-MM-DD): "); LocalDate date = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); LocalTime start = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); LocalTime end = LocalTime.parse(sc.nextLine());
                        Shift shift = new Shift(date, start, end);
                        System.out.print("Manager ID allocating shift: "); String mId = sc.nextLine();
                        careHome.allocateShift(stId, shift, mId);
                    }
                    case 4 -> {
                        System.out.print("Resident ID: "); String resId = sc.nextLine();
                        System.out.print("Target Bed ID: "); String targetBed = sc.nextLine();
                        System.out.print("Staff ID moving resident (must be Nurse): "); String staffMover = sc.nextLine();
                        careHome.moveResident(resId, targetBed, staffMover);
                    }
                    case 5 -> {
                        System.out.print("Resident ID: "); String rid = sc.nextLine();
                        System.out.print("Prescription ID: "); String pid = sc.nextLine();
                        System.out.print("Doctor ID: "); String docId = sc.nextLine();
                        Prescription p = new Prescription(pid, docId);
                        System.out.print("Medicine Name: "); String medName = sc.nextLine();
                        System.out.print("Dose: "); String dose = sc.nextLine();
                        System.out.print("Time (HH:MM): "); java.time.LocalTime medTime = java.time.LocalTime.parse(sc.nextLine());
                        p.addMedicine(new MedicineEntry(medName,dose,medTime));
                        careHome.attachPrescription(rid,p,docId);
                    }
                    case 6 -> {
                        System.out.print("Resident ID: "); String uRid = sc.nextLine();
                        System.out.print("Prescription ID: "); String uPid = sc.nextLine();
                        System.out.print("Medicine Name: "); String uMedName = sc.nextLine();
                        System.out.print("Dose: "); String uDose = sc.nextLine();
                        System.out.print("Time (HH:MM): "); java.time.LocalTime uTime = java.time.LocalTime.parse(sc.nextLine());
                        System.out.print("Doctor ID updating: "); String uDocId = sc.nextLine();
                        careHome.updatePrescription(uRid,uPid,new MedicineEntry(uMedName,uDose,uTime), uDocId);
                    }
                    case 7 -> {
                        System.out.print("Resident ID: "); String aRid = sc.nextLine();
                        System.out.print("Prescription ID: "); String aPid = sc.nextLine();
                        System.out.print("Medicine Name: "); String aMed = sc.nextLine();
                        System.out.print("Staff ID administering (Nurse/Doctor): "); String aStaff = sc.nextLine();
                        careHome.administerMedicine(aRid,aPid,aMed,aStaff);
                    }
                    case 8 -> careHome.showLogs();
                    case 9 -> {
                        System.out.print("Manager ID performing change: "); String mgrId = sc.nextLine();
                        System.out.print("Target Staff ID: "); String tId = sc.nextLine();
                        System.out.print("New Password: "); String newPass = sc.nextLine();
                        careHome.modifyStaffPassword(tId, newPass, mgrId);
                    }
                    case 10 -> {
                        System.out.print("Bed ID: "); String cbId = sc.nextLine();
                        System.out.print("Staff ID checking (Doctor/Nurse): "); String cbStaff = sc.nextLine();
                        careHome.checkResidentDetails(cbId, cbStaff);
                    }
                    case 11 -> {
                        System.out.print("Staff ID: "); String msId = sc.nextLine();
                        System.out.println("Enter OLD shift details:");
                        System.out.print("Date (YYYY-MM-DD): "); LocalDate oldDate = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); LocalTime oldStart = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); LocalTime oldEnd = LocalTime.parse(sc.nextLine());
                        Shift oldShift = new Shift(oldDate, oldStart, oldEnd);

                        System.out.println("Enter NEW shift details:");
                        System.out.print("Date (YYYY-MM-DD): "); LocalDate newDate = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); LocalTime newStart = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); LocalTime newEnd = LocalTime.parse(sc.nextLine());
                        Shift newShift = new Shift(newDate, newStart, newEnd);

                        System.out.print("Manager ID modifying shift: "); String modMgr = sc.nextLine();
                        careHome.modifyShift(msId, oldShift, newShift, modMgr);
                    }
                    case 12 -> {
                        careHome.checkCompliance();
                        System.out.println("Compliance check passed");
                    }
                    case 13 -> running = false;
                    case 14 -> {
                        System.out.print("Staff ID: "); String st = sc.nextLine();
                        var list = careHome.listShifts(st);
                        if (list.isEmpty()) System.out.println("No shifts.");
                        else list.forEach(s -> System.out.println(" - " + s));
                    }
                    case 15 -> {
                        System.out.print("Staff ID: "); String st = sc.nextLine();
                        System.out.print("Date (YYYY-MM-DD): "); var d = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); var s = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); var e = LocalTime.parse(sc.nextLine());
                        System.out.print("Manager ID: "); String m = sc.nextLine();
                        careHome.cancelShift(st, new Shift(d, s, e), m);
                    }
                    case 16 -> {
                        System.out.print("Manager ID: "); String m = sc.nextLine();
                        System.out.print("Staff A ID: "); String a = sc.nextLine();
                        System.out.print("Shift currently owned by A to give to B - Date: "); var dAB = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); var sAB = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); var eAB = LocalTime.parse(sc.nextLine());

                        System.out.print("Staff B ID: "); String b = sc.nextLine();
                        System.out.print("Shift currently owned by B to give to A - Date: "); var dBA = LocalDate.parse(sc.nextLine());
                        System.out.print("Start (HH:MM): "); var sBA = LocalTime.parse(sc.nextLine());
                        System.out.print("End (HH:MM): "); var eBA = LocalTime.parse(sc.nextLine());

                        careHome.swapShifts(
                                a, b,
                                new Shift(dAB, sAB, eAB),
                                new Shift(dBA, sBA, eBA),
                                m
                        );
                    }
                    case 17 -> {
                        System.out.print("Week start (YYYY-MM-DD): ");
                        var start = LocalDate.parse(sc.nextLine());
                        var nurses = careHome.getStaffDAO().getAllNurseIds();
                        var doctors = careHome.getStaffDAO().getAllDoctorIds();
                        System.out.print("Manager ID: "); var mid = sc.nextLine();
                        careHome.autoAssignWeeklyCoverage(start, nurses, doctors, mid);
                        System.out.println("Auto-rostered week " + start + " to " + start.plusDays(6));
                    }

                    default -> System.out.println("Invalid option!");

                }
            } catch(Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
        sc.close();
    }
}
