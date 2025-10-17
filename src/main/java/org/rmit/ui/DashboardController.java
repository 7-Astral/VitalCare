package org.rmit.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.rmit.controller.CareHome;
import org.rmit.model.Doctor;
import org.rmit.model.Nurse;
import org.rmit.model.Shift;
import org.rmit.model.Staff;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


public class DashboardController {

    @FXML private Label lblOccupancy;
    @FXML private Label lblOccSub;
    @FXML private Label lblNursesNow;
    @FXML private Label lblNursesNowList;
    @FXML private Label lblDoctorToday;
    @FXML private Label lblDoctorTodayList;
    @FXML private Label lblCompliance;

    @FXML private TableView<Row> tblCompliance;
    @FXML private TableColumn<Row, String> colDay;
    @FXML private TableColumn<Row, String> colAM;
    @FXML private TableColumn<Row, String> colPM;
    @FXML private TableColumn<Row, String> colDoc;
    @FXML private TableColumn<Row, String> colNote;

    private final CareHome careHome = CareHome.getInstance();
    private int lastOccupancy = -1;

    @FXML
    public void initialize() {
        colDay.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().date));
        colAM.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().am));
        colPM.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().pm));
        colDoc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().doc));
        colNote.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().note));

        refresh();
    }

    @FXML
    public void refresh() {
        updateOccupancy();
        updateDutyNowAndDoctorToday();
        updateCompliance();
    }

    private void updateOccupancy() {
        int totalBeds = careHome.listFreeBeds().size() + careHome.listResidents().size();
        int occupied = careHome.listResidents().size();
        int pct = (totalBeds == 0) ? 0 : (int) Math.round(occupied * 100.0 / totalBeds);

        String trend = "";
        if (lastOccupancy != -1) {
            if (pct > lastOccupancy) trend = " 📈";
            else if (pct < lastOccupancy) trend = " 📉";
        }
        lastOccupancy = pct;

        lblOccupancy.setText(pct + "%" + trend);
        lblOccSub.setText(occupied + " / " + totalBeds + " occupied");
    }

    private void updateDutyNowAndDoctorToday() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        Set<String> nursesNow = new LinkedHashSet<>();
        Set<String> doctorsToday = new LinkedHashSet<>();

        for (Staff s : careHome.listStaff()) {
            List<Shift> shifts = careHome.listShiftsOnDate(s.getStaffId(), today);
            for (Shift sh : shifts) {
                if (sh.covers(now)) {
                    if (s instanceof Nurse) nursesNow.add(s.getName());
                }
                if (s instanceof Doctor && sh.getDurationHours() >= 1) {
                    doctorsToday.add(s.getName());
                }
            }
        }

        lblNursesNow.setText(String.valueOf(nursesNow.size()));
        lblNursesNowList.setText(nursesNow.isEmpty() ? "—" : String.join(", ", nursesNow));

        lblDoctorToday.setText(String.valueOf(doctorsToday.size()));
        lblDoctorTodayList.setText(doctorsToday.isEmpty() ? "—" : String.join(", ", doctorsToday));
    }

    private void updateCompliance() {
        try {
            careHome.checkCompliance();
            lblCompliance.setText("✅ OK");
            lblCompliance.setStyle("-fx-text-fill:#16a34a;"); // green
        } catch (Exception e) {
            lblCompliance.setText("⚠️ Issue");
            lblCompliance.setStyle("-fx-text-fill:#dc2626;"); // red
        }

        LocalDate start = LocalDate.now();
        List<Row> rows = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            boolean am = false, pm = false, doc = false;
            List<String> notes = new ArrayList<>();

            for (Staff s : careHome.listStaff()) {
                for (Shift sh : careHome.listShiftsOnDate(s.getStaffId(), day)) {
                    if (s instanceof Nurse) {
                        if (sh.matches(8,16)) am = true;
                        if (sh.matches(14,22)) pm = true;
                    } else if (s instanceof Doctor) {
                        if (sh.getDurationHours() >= 1) doc = true;
                    }
                }
            }

            if (!am) notes.add("No nurse 08–16");
            if (!pm) notes.add("No nurse 14–22");
            if (!doc) notes.add("No doctor ≥1h");

            rows.add(new Row(
                    day.toString(),
                    am ? "✓" : "✗",
                    pm ? "✓" : "✗",
                    doc ? "✓" : "✗",
                    notes.isEmpty() ? "OK" : String.join("; ", notes)
            ));
        }

        tblCompliance.setItems(FXCollections.observableArrayList(rows));
    }

    public static class Row {
        public final String date, am, pm, doc, note;
        public Row(String date, String am, String pm, String doc, String note) {
            this.date = date; this.am = am; this.pm = pm; this.doc = doc; this.note = note;
        }
    }
}
