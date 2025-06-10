package de.hhn.it.devtools.apis.plantcare;

import de.hhn.it.devtools.components.plantcare.PlantManagerSingleton;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

// JavaFX-Anwendungsklasse
public class DemoPlantCareUsage extends Application {

  @Override
  public void start(Stage primaryStage) {
    // Titel des Fensters
    primaryStage.setTitle("PlantCare Demo");

    // Pflanze: Tulpe
    PlantCareInstruction tulpeInstr = new PlantCareInstruction(30, 2); // minFeuchtigkeit, Gießintervall in Tagen
    PlantSpecies tulpe = new PlantSpecies("Tulpe", tulpeInstr, "18–25°C", "Not too moist"); // Art + Pflegehinweise
    Plant tulpe1 = new Plant("Tulpe 1", tulpe, "Fensterbank"); // Konkrete Pflanze

    // Pflanze: Kaktus
    PlantCareInstruction kaktusInstr = new PlantCareInstruction(10, 14);
    PlantSpecies kaktus = new PlantSpecies("Kaktus", kaktusInstr, "20–35°C", "Dry");
    Plant kaktus1 = new Plant("Kaktus 1", kaktus, "Regal");

    // Pflanzen in die zentrale Verwaltung eintragen
    PlantManagerSingleton plantManager = PlantManagerSingleton.getInstance();
    plantManager.addPlant(tulpe1);
    plantManager.addPlant(kaktus1);

    // UI-Komponenten erstellen
    PlantOverview overview = new PlantOverview();               // Linke Seite – Pflanzenübersicht
    ControlInterfaceScreen controlPanel = new ControlInterfaceScreen(); // Rechte Seite – Steuerung

    // UI zusammenfügen (nebeneinander)
    HBox root = new HBox(overview, controlPanel);
    root.setSpacing(20);

    // Szene erzeugen und anzeigen
    Scene scene = new Scene(root, 1200, 800);
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  // Startpunkt der Anwendung
  public static void main(String[] args) {
    Application.launch(args);
  }
}