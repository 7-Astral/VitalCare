package org.rmit.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.rmit.controller.CareHome;
import org.rmit.util.DataInitializer;
import org.rmit.ui.Session;

public class FXMain extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        CareHome ch = CareHome.getInstance();
        DataInitializer.seedIfEmpty(ch);


        var loginDialog = new javafx.scene.control.Dialog<Void>();
        loginDialog.setTitle("Login");
        var loginUrl = FXMain.class.getResource("/ui/LoginDialog.fxml");
        if (loginUrl == null) throw new IllegalStateException("Missing /ui/LoginDialog.fxml");
        var loginRoot = javafx.fxml.FXMLLoader.load(loginUrl);
        javafx.scene.Parent root1 = (javafx.scene.Parent) loginRoot;
        loginDialog.getDialogPane().setContent(root1);
        loginDialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CLOSE);
        loginDialog.showAndWait();

        if (!Session.loggedIn()) {
            javafx.application.Platform.exit();
            return;
        }


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/MainView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1200, 780);
        scene.getStylesheets().add(getClass().getResource("/ui/styles.css").toExternalForm());

        stage.setTitle("CareHome — Hospital Operations Console");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
