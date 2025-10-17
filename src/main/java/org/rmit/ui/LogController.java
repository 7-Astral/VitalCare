package org.rmit.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.rmit.controller.CareHome;
import org.rmit.model.LogEntry;

public class LogController {
    @FXML private TableView<LogEntry> tblLogs;
    @FXML private TableColumn<LogEntry, String> colTs, colStaff, colAction;

    private final CareHome careHome = CareHome.getInstance();
    private final ObservableList<LogEntry> data = FXCollections.observableArrayList();

    @FXML public void initialize() {
        colTs.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTimestamp().toString()));
        colStaff.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStaffId()));
        colAction.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getAction()));
        tblLogs.setItems(data);
        refresh();
    }

    @FXML public void onRefresh() { refresh(); }

    private void refresh() {
        data.setAll(careHome.listLogs());
    }
}
