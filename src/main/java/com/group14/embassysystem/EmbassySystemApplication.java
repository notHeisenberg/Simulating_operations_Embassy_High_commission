package com.group14.embassysystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Starts the Embassy System and provides scene navigation for the login flow.
 */
public class EmbassySystemApplication extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        changeScene("/com/group14/embassysystem/LoginDashboard.fxml", "Embassy System - Login");
        primaryStage.show();
    }

    public static void changeScene(String fxmlPath, String title) throws IOException {
        URL resource = EmbassySystemApplication.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("FXML file was not found: " + fxmlPath);
        }

        Parent root = FXMLLoader.load(resource);
        primaryStage.setTitle(title);
        primaryStage.setScene(new Scene(root));
    }

    public static void main(String[] args) {
        launch();
    }
}
