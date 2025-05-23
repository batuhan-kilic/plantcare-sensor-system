package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantManagerSingleton;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;

public class AddPlantForm {
    private final VBox root = new VBox(10);
    private File selectedImageFile = null;

    public AddPlantForm() {
        root.setPadding(new Insets(20));

        Label title = new Label("PLANT CONTROLS");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Plant name");

        TextField locationField = new TextField();
        locationField.setPromptText("Location");

        ImageView preview = new ImageView();
        preview.setFitWidth(150);
        preview.setFitHeight(100);

        Button uploadBtn = new Button("Upload Image");
        uploadBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            File file = chooser.showOpenDialog(null);
            if (file != null) {
                selectedImageFile = file;
                preview.setImage(new Image(file.toURI().toString()));
            }
        });

        Button sensorBtn = new Button("Assign Sensors"); // optional

        TextField minTemp = new TextField("10");
        TextField maxTemp = new TextField("25");
        TextField idealLight = new TextField("6h of Light");
        TextField idealMoisture = new TextField("50");

        TextArea careInstructions = new TextArea();
        careInstructions.setPromptText("Custom Care Instructions");
        careInstructions.setPrefRowCount(5);

        Button addBtn = new Button("+ ADD PLANT");
        addBtn.setOnAction(e -> {
            String name = nameField.getText();
            String location = locationField.getText();
            String idealTemp = minTemp.getText();
            String idealMoistureValue = idealMoisture.getText();
            String idealLightValue = idealLight.getText();

            if (name.isEmpty()) return;

            double minMoisture = 30;
            int interval = 3;
            PlantCareInstruction careInstruction = new PlantCareInstruction(minMoisture, interval);
            PlantSpecies species = new PlantSpecies(name, careInstruction, idealTemp, idealMoistureValue, idealLightValue);

            Plant plant = new Plant(name, species, location);
            PlantManagerSingleton.getInstance().addPlant(plant);
            SceneNavigator.switchScene(new PlantOverview().getScene());
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Min Temperature:"), 0, 0);
        grid.add(minTemp, 1, 0);
        grid.add(new Label("Max Temperature:"), 0, 1);
        grid.add(maxTemp, 1, 1);
        grid.add(new Label("Ideal Light:"), 0, 2);
        grid.add(idealLight, 1, 2);
        grid.add(new Label("Ideal Moisture:"), 0, 3);
        grid.add(idealMoisture, 1, 3);

        root.getChildren().addAll(
            title,
            nameField,
            locationField,
            uploadBtn,
            preview,
            sensorBtn,
            grid,
            new Label("Custom Care Instructions:"),
            careInstructions,
            addBtn
        );
    }

    public Scene getScene() {
        return new Scene(root, 400, 600);
    }
}
