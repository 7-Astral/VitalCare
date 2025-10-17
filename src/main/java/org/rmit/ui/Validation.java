package org.rmit.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.time.LocalDate;
import java.time.LocalTime;

public final class Validation {
    private Validation() {}
    public static boolean require(TextField tf, Label err, String name){
        if (tf.getText()==null || tf.getText().isBlank()){
            set(tf,err,name+" is required"); return false;
        } clear(tf,err); return true;
    }
    public static LocalDate date(TextField tf, Label err, String name){
        try { clear(tf,err); return LocalDate.parse(tf.getText().trim()); }
        catch(Exception e){ set(tf,err,name+" must be YYYY-MM-DD"); return null; }
    }
    public static LocalTime time(TextField tf, Label err, String name){
        try { clear(tf,err); return LocalTime.parse(tf.getText().trim()); }
        catch(Exception e){ set(tf,err,name+" must be HH:MM"); return null; }
    }
    private static void set(TextField tf, Label err, String msg){ tf.setStyle("-fx-border-color:#ef4444;"); if(err!=null) err.setText(msg); }
    private static void clear(TextField tf, Label err){ tf.setStyle(""); if(err!=null) err.setText(""); }
}
