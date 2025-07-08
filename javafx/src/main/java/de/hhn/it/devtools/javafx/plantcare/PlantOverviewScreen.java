package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.Set;

public class PlantOverviewScreen {

  private final VBox root;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  public PlantOverviewScreen(PlantCareService plantCareService, MainView mainView) {
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));

    Label title = new Label("Your Plants");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    Button addButton = new Button("Add New Plant");
    addButton.setOnAction(e -> mainView.showAddPlantForm());

    TilePane plantGrid = new TilePane();
    plantGrid.setHgap(15);
    plantGrid.setVgap(15);
    plantGrid.setPadding(new Insets(10));

    Set<Plant> plants = plantCareService.getPlants();
    for (Plant plant : plants) {
      Button plantButton = new Button(plant.getName() + " (" + plant.getLocation() + ")");
      plantButton.setPrefWidth(150);
      plantButton.setOnAction(e -> mainView.showPlantDetail(plant.getName()));
      plantGrid.getChildren().add(plantButton);
    }

    root.getChildren().addAll(title, addButton, plantGrid);
  }

  public VBox getView() {
    return root;
  }
}