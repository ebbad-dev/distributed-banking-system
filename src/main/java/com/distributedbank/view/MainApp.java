package com.distributedbank.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load Main Menu FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/distributedbank/view/fxml/MainMenu.fxml")
            );

            Scene scene = new Scene(loader.load(), 1000, 650);

            primaryStage.setTitle("Distributed Banking System");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

