package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantManagerSingleton;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class DemoPlantCareUsage extends Application {

  @Override
  public void start(Stage primaryStage) {
    primaryStage.setTitle("PlantCare Demo");

    PlantCareInstruction tulpeInstr = new PlantCareInstruction(30, 2);
    PlantSpecies tulpe = new PlantSpecies("Tulpe", tulpeInstr, "18–25°C", "Not too moist");
    Plant tulpe1 = new Plant("Tulpe 1", tulpe, "Fensterbank");

    PlantCareInstruction kaktusInstr = new PlantCareInstruction(10, 14);
    PlantSpecies kaktus = new PlantSpecies("Kaktus", kaktusInstr, "20–35°C", "Dry");
    Plant kaktus1 = new Plant("Kaktus 1", kaktus, "Regal");

    PlantManagerSingleton plantManager = PlantManagerSingleton.getInstance();
    plantManager.addPlant(tulpe1);
    plantManager.addPlant(kaktus1);

    PlantOverview overview = new PlantOverview();
    ControlInterfaceScreen controlPanel = new ControlInterfaceScreen();

    HBox root = new HBox(overview, controlPanel);
    root.setSpacing(20);

    Scene scene = new Scene(root, 1200, 800);
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
