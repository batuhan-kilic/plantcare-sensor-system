package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.Set;

public class PlantDetailScreen {

    private final VBox root;
    private final PlantCareService plantCareService;
    private final MainView mainView;

    public PlantDetailScreen(PlantCareService plantCareService, String plantName, MainView mainView) {
        this.plantCareService = plantCareService;
        this.mainView = mainView;

        root = new VBox(15);
        root.setPadding(new Insets(20));

        Optional<Plant> plantOpt = findPlantByName(plantName);
        if (plantOpt.isEmpty()) {
            Label error = new Label("Plant not found.");
            root.getChildren().add(error);
            return;
        }

        Plant plant = plantOpt.get();
        Label title = new Label("Details for: " + plant.getName());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label location = new Label("Location: " + plant.getLocation());
        Label species = new Label("Species: " + plant.getSpecies().getName());

        PlantCondition current = plantCareService.getCurrentCondition(plant);
        Label tempLabel = new Label("Temperature: " + current.temperature() + " °C");
        Label moistureLabel = new Label("Moisture: " + current.moisture() + " %");

        Label statusLabel = new Label();
        IdealCondition ideal = new IdealCondition(
                plant.getSpecies().getMaxIdealTemperature(),
                plant.getSpecies().getMinIdealTemperature(),
                plant.getSpecies().getIdealMoisture()
        );

        boolean healthy = plantCareService.isHealthy(current, ideal);
        statusLabel.setText(healthy ? "Status: Healthy ✅" : "Status: Needs Attention ⚠️");

        Label careTipsTitle = new Label("Care Tips:");
        ListView<String> careTipsList = new ListView<>();
        careTipsList.getItems().addAll(plantCareService.getCareTips(plant));

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> mainView.showPlantOverview());

        root.getChildren().addAll(title, location, species, tempLabel, moistureLabel, statusLabel, careTipsTitle, careTipsList, backButton);
    }

    private Optional<Plant> findPlantByName(String name) {
        Set<Plant> plants = plantCareService.getPlants();
        return plants.stream().filter(p -> p.getName().equalsIgnoreCase(name)).findFirst();
    }

    public VBox getView() {
        return root;
    }
}