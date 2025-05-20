package de.hhn.it.devtools.javafx.plantcare;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneNavigator {
    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void switchScene(Scene scene) {
        primaryStage.setScene(scene);
    }
}
