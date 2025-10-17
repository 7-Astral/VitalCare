package org.rmit.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.rmit.controller.CareHome;
import org.rmit.exceptions.ShiftViolationException;
import org.rmit.exceptions.UnauthorizedActionException;
import org.rmit.model.Shift;

import java.time.LocalDate;
import java.util.List;

public class ShiftController {

    @FXML private TextField stId, date, start, end, mgr;
    @FXML private Label errAllocStaff, errAllocDate, errAllocStart, errAllocEnd;
    @FXML private TextField listStaff;
    @FXML private TextArea out;
    @FXML private TextField msStaff, oldDate, oldStart, oldEnd, newDate, newStart, newEnd, msMgr;
    @FXML private Label errModStaff, errOldDate, errOldStart, errOldEnd, errNewDate, errNewStart, errNewEnd;
    @FXML private TextField swapMgr, swapA, swapADate, swapAStart, swapAEnd, swapB, swapBDate, swapBStart, swapBEnd;
    @FXML private Label errSwapA, errSwapDateA, errSwapStartA, errSwapEndA, errSwapB, errSwapDateB, errSwapStartB, errSwapEndB;
    @FXML private TextField weekStart, autoMgr;
    @FXML private Button btnAllocate, btnModify, btnCancel, btnSwap, btnAutoRoster;

    private final CareHome careHome = CareHome.getInstance();

    @FXML
    public void initialize() {
        boolean canManage = Session.isManager();
        setManagedVisible(btnAllocate, canManage);
        setManagedVisible(btnModify, canManage);
        setManagedVisible(btnCancel, canManage);
        setManagedVisible(btnSwap, canManage);
        setManagedVisible(btnAutoRoster, canManage);
    }

    @FXML public void onAllocate() {
        if (!Auth.requireManager()) return;
        boolean ok = true;
        ok &= Validation.require(stId,  errAllocStaff, "Staff ID");
        var d = Validation.date(date,   errAllocDate,  "Date");  ok &= (d != null);
        var s = Validation.time(start,  errAllocStart, "Start"); ok &= (s != null);
        var e = Validation.time(end,    errAllocEnd,   "End");   ok &= (e != null);
        if (!ok) return;
        String managerId = fallbackManagerId(mgr);
        try {
            careHome.allocateShift(stId.getText().trim(), new Shift(d, s, e), managerId);
            MainController.toast("Shift allocated.");
        } catch (UnauthorizedActionException | ShiftViolationException ex) {
            Ui.error(ex.getMessage());
        } catch (Exception ex) {
            Ui.error("Failed to allocate shift.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onList() {
        out.clear();
        try {
            String staff = listStaff.getText() == null ? "" : listStaff.getText().trim();
            List<Shift> list = careHome.listShifts(staff);
            if (list.isEmpty()) out.appendText("No shifts.\n");
            else list.forEach(s -> out.appendText(s + "\n"));
        } catch (Exception ex) {
            Ui.error("Failed to list shifts.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onModify() {
        if (!Auth.requireManager()) return;
        if (!Ui.confirm("Modify shift", "Apply this modification?")) return;
        boolean ok = true;
        ok &= Validation.require(msStaff, errModStaff, "Staff ID");
        var od = Validation.date(oldDate,  errOldDate,  "Old date");  ok &= (od != null);
        var os = Validation.time(oldStart, errOldStart, "Old start"); ok &= (os != null);
        var oe = Validation.time(oldEnd,   errOldEnd,   "Old end");   ok &= (oe != null);
        var nd = Validation.date(newDate,  errNewDate,  "New date");  ok &= (nd != null);
        var ns = Validation.time(newStart, errNewStart, "New start"); ok &= (ns != null);
        var ne = Validation.time(newEnd,   errNewEnd,   "New end");   ok &= (ne != null);
        if (!ok) return;
        String managerId = fallbackManagerId(msMgr);
        try {
            careHome.modifyShift(msStaff.getText().trim(),
                    new Shift(od, os, oe),
                    new Shift(nd, ns, ne),
                    managerId);
            MainController.toast("Shift modified.");
        } catch (Exception ex) {
            Ui.error("Failed to modify shift.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onCancel() {
        if (!Auth.requireManager()) return;
        if (!Ui.confirm("Cancel shift", "Cancel the selected shift?")) return;
        boolean ok = true;
        ok &= Validation.require(msStaff, errModStaff, "Staff ID");
        var d = Validation.date(oldDate,  errOldDate,  "Date");  ok &= (d != null);
        var s = Validation.time(oldStart, errOldStart, "Start"); ok &= (s != null);
        var e = Validation.time(oldEnd,   errOldEnd,   "End");   ok &= (e != null);
        if (!ok) return;
        String managerId = fallbackManagerId(msMgr);
        try {
            careHome.cancelShift(msStaff.getText().trim(),
                    new Shift(d, s, e),
                    managerId);
            MainController.toast("Shift cancelled.");
        } catch (Exception ex) {
            Ui.error("Failed to cancel shift.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onSwap() {
        if (!Auth.requireManager()) return;
        if (!Ui.confirm("Swap shifts", "Swap these two shifts?")) return;
        boolean ok = true;
        ok &= Validation.require(swapA, errSwapA, "Staff A");
        var dA = Validation.date(swapADate, errSwapDateA, "A-Date");   ok &= (dA != null);
        var sA = Validation.time(swapAStart, errSwapStartA, "A-Start"); ok &= (sA != null);
        var eA = Validation.time(swapAEnd,   errSwapEndA,   "A-End");   ok &= (eA != null);
        ok &= Validation.require(swapB, errSwapB, "Staff B");
        var dB = Validation.date(swapBDate, errSwapDateB, "B-Date");   ok &= (dB != null);
        var sB = Validation.time(swapBStart, errSwapStartB, "B-Start"); ok &= (sB != null);
        var eB = Validation.time(swapBEnd,   errSwapEndB,   "B-End");   ok &= (eB != null);
        if (!ok) return;
        String managerId = fallbackManagerId(swapMgr);
        try {
            careHome.swapShifts(
                    swapA.getText().trim(),
                    swapB.getText().trim(),
                    new Shift(dB, sB, eB),
                    new Shift(dA, sA, eA),
                    managerId);
            MainController.toast("Shifts swapped.");
        } catch (Exception ex) {
            Ui.error("Failed to swap shifts.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onAutoRoster() {
        if (!Auth.requireManager()) return;
        try {
            var nurses = careHome.getAllNurseIds();
            var doctors = careHome.getAllDoctorIds();
            if (nurses.isEmpty() || doctors.isEmpty()) {
                Ui.error("Need at least one Nurse and one Doctor.");
                return;
            }
            LocalDate start = LocalDate.parse(weekStart.getText().trim());
            String managerId = fallbackManagerId(autoMgr);
            careHome.autoAssignWeeklyCoverage(start, nurses, doctors, managerId);
            MainController.toast("Auto-roster complete.");
        } catch (Exception ex) {
            Ui.error("Failed to auto-roster.\n\nDetails: " + ex.getMessage());
        }
    }

    private String fallbackManagerId(TextField tf) {
        String val = (tf!=null && tf.getText()!=null) ? tf.getText().trim() : "";
        return val.isEmpty() ? Session.staffId() : val;
    }

    private void setManagedVisible(javafx.scene.Node n, boolean v) {
        if (n == null) return;
        n.setVisible(v);
        n.setManaged(v);
    }
}
