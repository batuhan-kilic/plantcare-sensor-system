// Datei: PlantOverview.java
package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class PlantOverview {
    private final BorderPane root = new BorderPane();
    private final TilePane plantGrid = new TilePane();

    public PlantOverview() {
        // Linker Bereich – My Plants
        VBox leftPane = new VBox(10);
        leftPane.setPadding(new Insets(20));
        Text myPlantsTitle = new Text("MY PLANTS");
        myPlantsTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        plantGrid.setHgap(15);
        plantGrid.setVgap(15);
        ScrollPane scrollPane = new ScrollPane(plantGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(500);

        leftPane.getChildren().addAll(myPlantsTitle, scrollPane);

        // Rechter Bereich – Plant Controls (Add Plant)
        VBox rightPane = new VBox(10);
        rightPane.setPadding(new Insets(20));
        Text controlTitle = new Text("PLANT CONTROLS");
        controlTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Plant name:");

        TextField locationField = new TextField();
        locationField.setPromptText("Location:");

        ImageView imageView = new ImageView(new Image("https://via.placeholder.com/80"));
        imageView.setFitHeight(80);
        imageView.setFitWidth(80);

        Button assignSensors = new Button("Assign Sensors");

        TextField minTempField = new TextField("Min Temperature:");
        TextField maxTempField = new TextField("Max Temperature:");
        TextField idealLightField = new TextField("Ideal Light:");
        TextField idealMoistureField = new TextField("Ideal Moisture:");

        TextArea careInstructions = new TextArea("Custom Care Instructions:");
        careInstructions.setPrefHeight(100);

        Button addPlantBtn = new Button("+ ADD PLANT");
        addPlantBtn.setOnAction(e -> {
            String name = nameField.getText();
            String location = locationField.getText();
            double minMoisture = 30;
            int interval = 3;
            PlantCareInstruction care = new PlantCareInstruction(minMoisture, interval);
            PlantSpecies species = new PlantSpecies(name, care);
            Plant newPlant = new Plant(name, species);
            PlantManagerSingleton.getInstance().addPlant(newPlant);
            refreshPlantGrid();
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(minTempField, 0, 0);
        grid.add(maxTempField, 1, 0);
        grid.add(idealLightField, 0, 1);
        grid.add(idealMoistureField, 1, 1);

        rightPane.getChildren().addAll(
                controlTitle,
                new TextField("Search your plants"),
                nameField,
                locationField,
                imageView,
                assignSensors,
                grid,
                careInstructions,
                addPlantBtn
        );

        root.setLeft(leftPane);
        root.setRight(rightPane);
    }

    public void refreshPlantGrid() {
        plantGrid.getChildren().clear();
        for (Plant plant : PlantManagerSingleton.getInstance().getAllPlants()) {
            addPlantCard(plant);
        }
    }

    public Scene getScene() {
        return new Scene(root, 1200, 650);
    }

    private void addPlantCard(Plant plant) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f8f8f8;");

        ImageView image = new ImageView(new Image("https://via.placeholder.com/150"));
        image.setFitHeight(100);
        image.setFitWidth(150);

        Label moisture = new Label("FEUCHTIGKEIT");
        moisture.setStyle("-fx-background-color: blue; -fx-text-fill: white; -fx-padding: 2 4 2 4;");
        if (plant.needsWatering()) {
            moisture.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-padding: 2 4 2 4;");
        }

        card.getChildren().addAll(image, new Text(plant.getName()), new Text("Standort: " + plant.getSpecies().getName()), moisture);

        Button openButton = new Button("Open");
        openButton.setOnAction(e -> {
            PlantDetailView detailView = new PlantDetailView(plant);
            SceneNavigator.switchScene(detailView.getScene());
        });
        card.getChildren().add(openButton);

        plantGrid.getChildren().add(card);
    }
}