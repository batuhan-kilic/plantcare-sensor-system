// Datei: SceneNavigator.java
package de.hhn.it.devtools.javafx.plantcare;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneNavigator {
    private static Stage primaryStage;
    private static PlantOverview cachedOverview;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void switchScene(Scene scene) {
        primaryStage.setScene(scene);
    }

    public static void switchToOverview() {
        if (cachedOverview == null) {
            cachedOverview = new PlantOverview();
        }
        cachedOverview.refreshPlantGrid();
        switchScene(cachedOverview.getScene());
    }
}
