package de.hhn.it.devtools.javafx.plantcare;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainUI extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("PlantCare Overview");
        SceneNavigator.setStage(primaryStage);
        SceneNavigator.switchScene(new PlantOverview().getScene());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}