package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;

public class AddPlantScreen {

  private final VBox root = new VBox(15);
  private final PlantCareService plantCareService;
  private final MainView mainView;

  private File selectedImageFile = null;

  public AddPlantScreen(PlantCareService plantCareService, MainView mainView) {
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root.setPadding(new Insets(20));
    root.setAlignment(Pos.TOP_CENTER);

    TextField nameField = new TextField();
    nameField.setPromptText("Plant name");

    TextField locationField = new TextField();
    locationField.setPromptText("Location");

    ImageView imageView = new ImageView();
    imageView.setFitWidth(100);
    imageView.setFitHeight(100);
    imageView.setPreserveRatio(true);

    Button uploadButton = new Button("Upload");
    uploadButton.setOnAction(e -> {
      FileChooser fileChooser = new FileChooser();
      fileChooser.getExtensionFilters().add(
          new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.jpeg", "*.png")
      );
      File file = fileChooser.showOpenDialog(null);
      if (file != null) {
        selectedImageFile = file;
        imageView.setImage(new Image(file.toURI().toString()));
      }
    });

    TextField minTempField = new TextField();
    minTempField.setPromptText("Min Temperature");

    TextField maxTempField = new TextField();
    maxTempField.setPromptText("Max Temperature");

    TextField idealMoistureField = new TextField();
    idealMoistureField.setPromptText("Ideal Moisture");

    TextField wateringIntervalField = new TextField();
    wateringIntervalField.setPromptText("Watering Interval (days)");

    TextArea careInstructions = new TextArea();
    careInstructions.setPromptText("Custom Care Instructions");

    Button saveButton = new Button("+ ADD PLANT");
    saveButton.setOnAction(e -> {
      String name = nameField.getText();
      String location = locationField.getText();

      try {
        double minTemp = Double.parseDouble(minTempField.getText());
        double maxTemp = Double.parseDouble(maxTempField.getText());
        double idealMoisture = Double.parseDouble(idealMoistureField.getText());
        int wateringInterval = Integer.parseInt(wateringIntervalField.getText());
        String instructions = careInstructions.getText();

        if (name.isBlank() || location.isBlank()) {
          showAlert("Please fill in name and location.");
          return;
        }

        PlantCareInstruction instruction = new PlantCareInstruction(idealMoisture, wateringInterval);
        PlantSpecies species = new PlantSpecies("Custom", instruction, minTemp, maxTemp, 0);
        Plant plant = new Plant(name, species, location);

        if (selectedImageFile != null) {
          plant.setImagePath(selectedImageFile.toURI().toString());
        }
        plant.setCustomInstructions(instructions);

        plantCareService.registerPlant(plant, new MoistureSensor(), new TemperatureSensor());
        mainView.showPlantOverview();

      } catch (NumberFormatException ex) {
        showAlert("Temperature, moisture, and interval must be numeric.");
      }
    });

    Button cancelButton = new Button("Cancel");
    cancelButton.setOnAction(e -> mainView.showPlantOverview());

    HBox tempBox = new HBox(10, minTempField, maxTempField);
    tempBox.setAlignment(Pos.CENTER);

    VBox imageBox = new VBox(5, uploadButton, imageView);
    imageBox.setAlignment(Pos.CENTER);

    root.getChildren().addAll(
        nameField,
        locationField,
        imageBox,
        tempBox,
        idealMoistureField,
        wateringIntervalField,
        careInstructions,
        saveButton,
        cancelButton
    );
  }

  private void showAlert(String msg) {
    Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
    alert.showAndWait();
  }

  public VBox getView() {
    return root;
  }
}