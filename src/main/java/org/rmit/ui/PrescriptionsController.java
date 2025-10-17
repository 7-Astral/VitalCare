package org.rmit.ui;

import javafx.fxml.FXML;
import javafx.scene.control.TitledPane;
import javafx.scene.control.TextField;
import org.rmit.controller.CareHome;
import org.rmit.exceptions.UnauthorizedActionException;
import org.rmit.model.MedicineEntry;
import org.rmit.model.Prescription;

import java.time.LocalTime;

public class PrescriptionsController {

    @FXML private TextField cRid, cPid, cDoc, cMed, cDose, cTime;
    @FXML private TextField uRid, uPid, uDoc, uMed, uDose, uTime;
    @FXML private TextField aRid, aPid, aMed;

    @FXML private TitledPane paneCreate, paneUpdate, paneAdmin;

    private final CareHome careHome = CareHome.getInstance();

    @FXML public void initialize() {
        if (Session.isDoctor()) {
            if (cDoc != null) cDoc.setText(Session.staffId());
            if (uDoc != null) uDoc.setText(Session.staffId());
        }

        applyRoleUI();
    }

    private void applyRoleUI() {
        boolean isDoctor = Session.isDoctor();
        boolean isNurse  = Session.isNurse();
        boolean isManager = Session.isManager();

        if (paneCreate != null) { paneCreate.setVisible(isDoctor); paneCreate.setManaged(isDoctor); }
        if (paneUpdate != null) { paneUpdate.setVisible(isDoctor); paneUpdate.setManaged(isDoctor); }

        boolean canAdmin = isDoctor || isNurse;
        if (paneAdmin != null) { paneAdmin.setVisible(canAdmin); paneAdmin.setManaged(canAdmin); }

//        // Optional: if you want managers to see nothing here
//        if (isManager && !isDoctor && !isNurse) {
//            Ui.warn("Managers do not have access to prescriptions.");
//        }
    }

    // ---------------- Doctor-only ----------------
//    @FXML public void onCreatePrescription() {
//        if (!Auth.requireDoctor()) return;
//
//        String rid = safe(cRid), pid = safe(cPid), doc = safe(cDoc);
//        String med = safe(cMed), dose = safe(cDose), time = safe(cTime);
//
//        if (rid.isEmpty() || pid.isEmpty() || med.isEmpty() || dose.isEmpty() || time.isEmpty()) {
//            Ui.error("All fields are required.");
//            return;
//        }
//        if (doc.isEmpty()) doc = Session.staffId();
//        System.out.print("LOg"+doc);
//        LocalTime t;
//        try { t = LocalTime.parse(time); }
//        catch (Exception e){ Ui.error("Time must be HH:MM"); return; }
//
//        try {
//            var p = new Prescription(pid, doc);
//            p.addMedicine(new MedicineEntry(med, dose, t));
//            careHome.attachPrescription(rid, p, doc);
//            Ui.info("Prescription created.");
//            cPid.clear(); cMed.clear(); cDose.clear(); cTime.clear();
//        } catch (UnauthorizedActionException uae) {
//            Ui.error("Only Doctors can create prescriptions.");
//        } catch (Exception ex) {
//            Ui.error("Failed to create prescription.\n\nDetails: " + ex.getMessage());
//        }
//    }

    @FXML public void onCreatePrescription() {
        if (!Auth.requireDoctor()) return;

        try {
            String rid = cRid.getText().trim();
            String pid = cPid.getText().trim();

            String byDoctorId = Session.staffId();

            String doctorId = (cDoc.getText() == null || cDoc.getText().trim().isEmpty())
                    ? byDoctorId
                    : cDoc.getText().trim();
            var p = new Prescription(pid, doctorId);
            p.addMedicine(new MedicineEntry(
                    cMed.getText().trim(),
                    cDose.getText().trim(),
                    java.time.LocalTime.parse(cTime.getText().trim())
            ));
            careHome.attachPrescription(rid, p, byDoctorId);
            MainController.toast("Prescription created.");
        } catch (org.rmit.exceptions.UnauthorizedActionException ex) {
            MainController.error("Only Doctors can create prescriptions.");
        } catch (Exception ex) {
            MainController.error(ex.getMessage());
        }
    }

    @FXML public void onUpdatePrescription() {
        if (!Auth.requireDoctor()) return;

        String rid = safe(uRid), pid = safe(uPid), doc = safe(uDoc);
        String med = safe(uMed), dose = safe(uDose), time = safe(uTime);

        if (rid.isEmpty() || pid.isEmpty() || med.isEmpty() || dose.isEmpty() || time.isEmpty()) {
            Ui.error("All fields are required.");
            return;
        }
        if (doc.isEmpty()) doc = Session.staffId();

        LocalTime t;
        try { t = LocalTime.parse(time); }
        catch (Exception e){ Ui.error("Time must be HH:MM"); return; }

        try {
            var me = new MedicineEntry(med, dose, t);
            careHome.updatePrescription(rid, pid, me, doc);
            Ui.info("Medicine added to prescription.");
            uMed.clear(); uDose.clear(); uTime.clear();
        } catch (UnauthorizedActionException uae) {
            Ui.error("Only Doctors can update prescriptions.");
        } catch (Exception ex) {
            Ui.error("Failed to update prescription.\n\nDetails: " + ex.getMessage());
        }
    }

    @FXML public void onAdminister() {
        if (!Auth.requireNurseOrDoctor()) return;

        String rid = safe(aRid), pid = safe(aPid), med = safe(aMed);
        if (rid.isEmpty() || pid.isEmpty() || med.isEmpty()) {
            Ui.error("Resident ID, Prescription ID and Medicine are required.");
            return;
        }

        try {
            careHome.administerMedicine(rid, pid, med, Session.staffId());
            Ui.info("Medicine administered.");
            aMed.clear();
        } catch (UnauthorizedActionException uae) {
            Ui.error("Only Nurse/Doctor can administer.");
        } catch (Exception ex) {
            Ui.error("Failed to administer medicine.\n\nDetails: " + ex.getMessage());
        }
    }

    private static String safe(TextField tf) {
        return (tf==null || tf.getText()==null) ? "" : tf.getText().trim();
    }
}
