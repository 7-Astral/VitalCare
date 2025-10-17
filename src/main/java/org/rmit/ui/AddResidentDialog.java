package org.rmit.ui;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.rmit.controller.CareHome;
import org.rmit.exceptions.BedOccupiedException;
import org.rmit.exceptions.UnauthorizedActionException;
import org.rmit.model.Resident;

public class AddResidentDialog {
    @FXML private TextField rid, rname, rage, rgen, bed, adder;

    private final CareHome careHome = CareHome.getInstance();

    @FXML public void onAdd() throws UnauthorizedActionException {
        try {
            if (rid.getText().isBlank() || rname.getText().isBlank() || rage.getText().isBlank()
                    || rgen.getText().isBlank() || bed.getText().isBlank() || adder.getText().isBlank()) {
                MainController.error("All fields are required.");
                return;
            }
            int age = Integer.parseInt(rage.getText().trim());
            var res = new Resident(rid.getText().trim(), rname.getText().trim(), age, rgen.getText().trim());
            if (! Session.staffId().equals(adder.getText().trim())) {
                MainController.error("You can't Use other Id");
                return;
            };
            if(Session.isNurse()) careHome.requireRosteredNow(adder.getText().trim());
            careHome.addResident(res, bed.getText().trim(), adder.getText().trim());
            MainController.toast("Resident added.");
            close();
        } catch (NumberFormatException nfe) {
            MainController.error("Age must be a number.");
        } catch (BedOccupiedException boe) {
            MainController.error("Bed occupied.");
        } catch (Exception ex) { MainController.error(ex.getMessage()); }
    }

    @FXML public void onCancel() { close(); }

    private void close() {
        ((Stage) rid.getScene().getWindow()).close();
    }
}
