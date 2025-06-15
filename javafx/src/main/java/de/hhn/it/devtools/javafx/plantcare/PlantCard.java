package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantCareServiceImpl;
import de.hhn.it.devtools.components.plantcare.SensorHistoryManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class PlantCard extends VBox {
    private final Label nameLabel = new Label();
    private final Label moistureLabel = new Label();
    private final Label warningLabel = new Label();
    private final Label careInstructionLabel = new Label();
    private final NotificationManager notificationManager;
    private final SensorHistoryGraph historyGraph;
    private final Plant plant;
    private final SensorHistoryManager historyManager;

    public PlantCard(Plant plant, PlantCareServiceImpl service) {
        this.plant = plant;
        this.historyManager = new SensorHistoryManager();

        nameLabel.setText("🌿 " + plant.getName());

        PlantCareInstruction instruction = plant.getSpecies().getCareInstruction();
        careInstructionLabel.setText("💡 Pflegehinweis: min. " + instruction.getMinMoisture() + "% Feuchtigkeit, alle " + instruction.getWateringIntervalDays() + " Tage gießen");

        notificationManager = new NotificationManager(warningLabel);
        historyGraph = new SensorHistoryGraph();

        getChildren().addAll(nameLabel, careInstructionLabel, moistureLabel, warningLabel, historyGraph);
        update(plant);
    }

    public void update(Plant plant) {
        moistureLabel.setText("Feuchtigkeit: " + String.format("%.1f", plant.getMoistureLevel()) + "%");
        notificationManager.updateNotification(plant);
        historyManager.recordMoisture(plant, plant.getMoistureLevel());
        historyGraph.updateData(historyManager.getMoistureHistory(plant));
    }
}
