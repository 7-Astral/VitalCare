//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.rmit.controller.CareHome;
//import org.rmit.exceptions.BedOccupiedException;
//import org.rmit.exceptions.ShiftViolationException;
//import org.rmit.exceptions.UnauthorizedActionException;
//import org.rmit.factory.StaffFactory;
//import org.rmit.model.*;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class CareHomeTest {
//
//    private CareHome careHome;
//
//    @BeforeEach
//    void setUp() {
//        careHome = CareHome.getInstance();
//    }
//
//    // ---------------- Staff Tests ----------------
//    @Test
//    void testAddAndModifyStaff() throws UnauthorizedActionException {
//        Staff mgr = StaffFactory.createStaff("manager","M001","Manager Mike","mmike","pass");
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(mgr);
//        careHome.addStaff(doc);
//
//        // Modify password by manager -> should succeed
//        careHome.modifyStaffPassword("D001","newpass123","M001");
//        assertEquals("newpass123", careHome.getStaff("D001").getPassword());
//
//        // Modify password by doctor -> should fail
//        assertThrows(UnauthorizedActionException.class, () ->
//                careHome.modifyStaffPassword("D001","hackpass","D001"));
//    }
//
//    // ---------------- Resident/Bed Tests ----------------
//    @Test
//    void testAddResidentToBed() throws BedOccupiedException {
//        Bed bed1 = new Bed("B01","Ward A");
//        careHome.addBed(bed1);
//
//        Resident res1 = new Resident("R001","Alice",80,"F");
//        careHome.addResident(res1,"B01","M001");
//        assertEquals(res1, bed1.getOccupant());
//
//        // Adding another resident to same bed -> exception
//        Resident res2 = new Resident("R002","Bob",70,"M");
//        assertThrows(BedOccupiedException.class, () ->
//                careHome.addResident(res2,"B01","M001"));
//    }
//
//    // ---------------- Shift Tests ----------------
//    @Test
//    void testAllocateShifts() throws UnauthorizedActionException, ShiftViolationException {
//        Staff mgr = StaffFactory.createStaff("manager","M001","Manager Mike","mmike","pass");
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(mgr);
//        careHome.addStaff(doc);
//
//        Shift shift1 = new Shift(LocalDate.now(), LocalTime.of(8,0), LocalTime.of(16,0));
//        Shift shift2 = new Shift(LocalDate.now(), LocalTime.of(16,0), LocalTime.of(20,0));
//        Shift shift3 = new Shift(LocalDate.now(), LocalTime.of(20,0), LocalTime.of(23,0));
//
//        // Valid shifts
//        careHome.allocateShift("D001",shift1,"M001");
//        careHome.allocateShift("D001",shift2,"M001");
//
//        // Exceed shifts -> exception
//        assertThrows(ShiftViolationException.class, () ->
//                careHome.allocateShift("D001",shift3,"M001"));
//    }
//
//    // ---------------- Move Resident Tests ----------------
//    @Test
//    void testMoveResident() throws UnauthorizedActionException, BedOccupiedException {
//        Staff nurse = StaffFactory.createStaff("nurse","N001","Nurse Joy","njoy","pass");
//        careHome.addStaff(nurse);
//
//        Bed bed1 = new Bed("B01","Ward A");
//        Bed bed2 = new Bed("B02","Ward A");
//        careHome.addBed(bed1);
//        careHome.addBed(bed2);
//
//        Resident res1 = new Resident("R001","Alice",80,"F");
//        careHome.addResident(res1,"B01","N001");
//
//        // Nurse moves resident -> succeed
//        careHome.moveResident("R001","B02","N001");
//        assertEquals(res1, bed2.getOccupant());
//        assertNull(bed1.getOccupant());
//
//        // Non-nurse move -> fail
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(doc);
//        assertThrows(UnauthorizedActionException.class, () ->
//                careHome.moveResident("R001","B01","D001"));
//    }
//
//    // ---------------- Prescription Tests ----------------
//    @Test
//    void testAttachAndUpdatePrescription() throws UnauthorizedActionException, BedOccupiedException {
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(doc);
//
//        Resident res1 = new Resident("R001","Alice",80,"F");
//        Bed bed1 = new Bed("B01","Ward A");
//        careHome.addBed(bed1);
//        careHome.addResident(res1,"B01","D001");
//
//        Prescription p1 = new Prescription("P001","D001");
//        MedicineEntry med1 = new MedicineEntry("Paracetamol","500mg", LocalTime.of(9,0));
//        p1.addMedicine(med1);
//
//        careHome.attachPrescription("R001",p1,"D001");
//
//        MedicineEntry med2 = new MedicineEntry("Ibuprofen","200mg", LocalTime.of(15,0));
//        careHome.updatePrescription("R001","P001",med2,"D001");
//
//        assertEquals(2,res1.getPrescriptions().get(0).getMedicines().size());
//    }
//
//    // ---------------- Administer Medicine Tests ----------------
//    @Test
//    void testAdministerMedicine() throws UnauthorizedActionException, BedOccupiedException {
//        Staff nurse = StaffFactory.createStaff("nurse","N001","Nurse Joy","njoy","pass");
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(nurse);
//        careHome.addStaff(doc);
//
//        Resident res1 = new Resident("R001","Alice",80,"F");
//        Bed bed1 = new Bed("B01","Ward A");
//        careHome.addBed(bed1);
//        careHome.addResident(res1,"B01","D001");
//
//        Prescription p1 = new Prescription("P001","D001");
//        MedicineEntry med1 = new MedicineEntry("Paracetamol","500mg", LocalTime.of(9,0));
//        p1.addMedicine(med1);
//        careHome.attachPrescription("R001",p1,"D001");
//
//        // Nurse administers -> succeed
//        careHome.administerMedicine("R001","P001","Paracetamol","N001");
//
//        // Unauthorized staff -> fail
//        Staff visitor = StaffFactory.createStaff("visitor","V001","Visitor Bob","vBob","pass");
//        careHome.addStaff(visitor);
//        assertThrows(UnauthorizedActionException.class, () ->
//                careHome.administerMedicine("R001","P001","Paracetamol","V001"));
//    }
//    @Test
//    void testModifyStaffPassword() throws UnauthorizedActionException {
//        Staff mgr = StaffFactory.createStaff("manager","M001","Manager Mike","mmike","pass");
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        careHome.addStaff(mgr);
//        careHome.addStaff(doc);
//
//        // Manager modifies password
//        careHome.modifyStaffPassword("D001","newpass123","M001");
//        assertEquals("newpass123", careHome.getStaff("D001").getPassword());
//
//        // Non-manager attempt -> exception
//        assertThrows(UnauthorizedActionException.class, () ->
//                careHome.modifyStaffPassword("D001","hackpass","D001"));
//    }
//    @Test
//    void testCheckResidentDetails() throws Exception {
//        Staff doc = StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass");
//        Staff nurse = StaffFactory.createStaff("nurse","N001","Nurse Joy","njoy","pass");
//        Staff mgr = StaffFactory.createStaff("manager","M001","Manager Mike","mmike","pass");
//
//        careHome.addStaff(doc);
//        careHome.addStaff(nurse);
//        careHome.addStaff(mgr);
//
//        Bed bed1 = new Bed("B01","Ward A");
//        careHome.addBed(bed1);
//        Resident res1 = new Resident("R001","Alice",80,"F");
//        careHome.addResident(res1,"B01","M001");
//
//        // Doctor can check
//        assertDoesNotThrow(() -> careHome.checkResidentDetails("B01","D001"));
//
//        // Nurse can check
//        assertDoesNotThrow(() -> careHome.checkResidentDetails("B01","N001"));
//
//        // Manager cannot check
//        assertThrows(UnauthorizedActionException.class, () ->
//                careHome.checkResidentDetails("B01","M001"));
//    }
//}