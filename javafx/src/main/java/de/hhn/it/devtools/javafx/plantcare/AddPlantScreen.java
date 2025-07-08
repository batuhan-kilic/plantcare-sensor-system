package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;

public class AddPlantScreen {

  private final VBox root;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  public AddPlantScreen(PlantCareService plantCareService, MainView mainView) {
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));

    Label title = new Label("Add New Plant");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    TextField nameField = new TextField();
    nameField.setPromptText("Plant Name");

    TextField locationField = new TextField();
    locationField.setPromptText("Location");

    ComboBox<PlantSpecies> speciesBox = new ComboBox<>();
    speciesBox.getItems().addAll(createPredefinedSpecies());

    Button saveButton = new Button("Save Plant");
    saveButton.setOnAction(e -> {
      String name = nameField.getText();
      String location = locationField.getText();
      PlantSpecies species = speciesBox.getValue();

      if (name.isBlank() || location.isBlank() || species == null) {
        showAlert("Please fill all fields!");
        return;
      }

      Plant plant = new Plant(name, species, location);
      plantCareService.registerPlant(plant, new MoistureSensor(), new TemperatureSensor());
      mainView.showPlantOverview();
    });

    Button cancelButton = new Button("Cancel");
    cancelButton.setOnAction(e -> mainView.showPlantOverview());

    root.getChildren().addAll(title, nameField, locationField, speciesBox, saveButton, cancelButton);
  }

  private List<PlantSpecies> createPredefinedSpecies() {
    PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
    PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);

    PlantSpecies tulip = new PlantSpecies("Tulip", tulipCare, 15.0, 25.0, 60.0);
    PlantSpecies cactus = new PlantSpecies("Cactus", cactusCare, 20.0, 35.0, 30.0);

    return List.of(tulip, cactus);
  }

  private void showAlert(String msg) {
    Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
    alert.showAndWait();
  }

  public VBox getView() {
    return root;
  }
}