// 📦 Modul: javafx
// Datei: MainUI.java
package de.hhn.it.devtools.javafx.plantcare;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import de.hhn.it.devtools.apis.plantcare.*;

import java.util.*;

public class MainUI extends Application {
    private PlantManager plantManager;
    private ScenarioController scenarioController;
    private SensorHistoryManager historyManager;
    private VBox plantList;
    private Map<Plant, PlantCard> plantCards;

    @Override
    public void start(Stage primaryStage) {
        plantManager = new PlantManager();
        scenarioController = new ScenarioController();
        historyManager = new SensorHistoryManager();
        plantCards = new HashMap<>();
        TimeManager timeManager = new TimeManager();

        plantList = new VBox(10);
        ScrollPane scrollPane = new ScrollPane(plantList);
        scrollPane.setFitToWidth(true);

        // Buttons
        Button addPlantButton = new Button("Neue Pflanze");
        addPlantButton.setOnAction(e -> {
            AddPlantDialog dialog = new AddPlantDialog();
            dialog.showAndWait().ifPresent(newPlant -> {
                plantManager.addPlant(newPlant);
                PlantCareServiceImpl service = plantManager.getServiceFor(newPlant);
                PlantCard card = new PlantCard(newPlant, service);
                plantCards.put(newPlant, card);
                plantList.getChildren().add(card);
            });
        });

        ScenarioSelector scenarioSelector = new ScenarioSelector();
        scenarioSelector.setOnAction(e -> scenarioController.setScenario(scenarioSelector.getValue()));

        VBox layout = new VBox(10, new Label("Szenario:"), scenarioSelector, addPlantButton, scrollPane);
        Scene scene = new Scene(layout, 400, 500);

        timeManager.startSimulation(() -> {
            plantManager.simulateAll();
            for (Plant plant : plantManager.getAllPlants()) {
                double adjusted = scenarioController.adjustMoisture(plant.getMoistureLevel());
                plant.setMoistureLevel(adjusted);
                historyManager.recordMoisture(plant, adjusted);
                javafx.application.Platform.runLater(() -> {
                    PlantCard card = plantCards.get(plant);
                    if (card != null) card.update(plant);
                });
            }
        });

        primaryStage.setTitle("PlantCare Monitoring – Mehrere Pflanzen");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}