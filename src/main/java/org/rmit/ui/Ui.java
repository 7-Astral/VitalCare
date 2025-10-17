package org.rmit.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public final class Ui {
    private Ui() {}
    public static void info(String msg){ var a=new Alert(Alert.AlertType.INFORMATION,msg); a.setHeaderText(null); a.showAndWait(); }
    public static void error(String msg){ var a=new Alert(Alert.AlertType.ERROR,msg); a.setHeaderText("Error"); a.showAndWait(); }
    public static boolean confirm(String title, String msg){
        var ok=new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        var cancel=new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        var a=new Alert(Alert.AlertType.CONFIRMATION,msg,ok,cancel);
        a.setTitle(title); a.setHeaderText(null);
        Optional<ButtonType> r=a.showAndWait();
        return r.isPresent() && r.get()==ok;
    }
}
