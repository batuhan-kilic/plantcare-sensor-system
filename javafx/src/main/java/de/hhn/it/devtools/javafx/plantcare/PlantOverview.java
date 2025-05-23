package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantManagerSingleton;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class PlantOverview {
    private final HBox root = new HBox();
    private final TilePane plantGrid = new TilePane();

    public PlantOverview() {
        root.setPadding(new Insets(20));
        root.setSpacing(20);

        // Linker Bereich – MY PLANTS
        VBox leftPane = new VBox(10);
        Text title = new Text("MY PLANTS");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        plantGrid.setHgap(15);
        plantGrid.setVgap(15);
        ScrollPane scroll = new ScrollPane(plantGrid);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(500);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        leftPane.getChildren().addAll(title, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        refreshPlantGrid();

        // Rechter Bereich – PLANT CONTROLS
        VBox rightPane = new VBox(10);
        rightPane.setStyle("-fx-background-color: #eaeaea; -fx-padding: 20px; -fx-pref-width: 300px;");

        Label controlTitle = new Label("PLANT CONTROLS");
        controlTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Plant name:");

        TextField locationField = new TextField();
        locationField.setPromptText("Location:");

        ImageView imageView = new ImageView(new Image("https://via.placeholder.com/100"));
        imageView.setFitHeight(100);
        imageView.setFitWidth(100);

        Button assignSensorBtn = new Button("Assign Sensors");

        TextField minTemp = new TextField();
        minTemp.setPromptText("Min Temperature:");

        TextField maxTemp = new TextField();
        maxTemp.setPromptText("Max Temperature:");

        TextField idealLight = new TextField();
        idealLight.setPromptText("Ideal Light:");

        TextField idealMoist = new TextField();
        idealMoist.setPromptText("Ideal Moisture:");

        TextArea care = new TextArea();
        care.setPromptText("Custom Care Instructions:");
        care.setPrefHeight(100);

        Button addBtn = new Button("+ ADD PLANT");
        addBtn.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        addBtn.setOnAction(e -> {
            String name = nameField.getText();
            String location = locationField.getText(); // ✅ NEU: Standort auslesen
            String idealTemp = minTemp.getText();
            String idealMoisture = idealMoist.getText();
            String idealLightValue = idealLight.getText();

            if (name.isEmpty()) return;

            double minMoisture = 30;
            int interval = 3;
            PlantCareInstruction careInstruction = new PlantCareInstruction(minMoisture, interval);
            PlantSpecies species = new PlantSpecies(name, careInstruction, idealTemp, idealMoisture, idealLightValue);

            Plant plant = new Plant(name, species, location); // ✅ NEU: richtiger Konstruktor
            PlantManagerSingleton.getInstance().addPlant(plant);
            refreshPlantGrid();
        });


        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(minTemp, 0, 0);
        grid.add(maxTemp, 1, 0);
        grid.add(idealLight, 0, 1);
        grid.add(idealMoist, 1, 1);

        TextField searchField = new TextField();
        searchField.setPromptText("Search your plants");

        rightPane.getChildren().addAll(controlTitle,
                searchField,
                nameField,
                locationField,
                imageView,
                assignSensorBtn,
                grid,
                care,
                addBtn);

        root.getChildren().addAll(leftPane, rightPane);
    }

    public void refreshPlantGrid() {
        plantGrid.getChildren().clear();
        for (Plant plant : PlantManagerSingleton.getInstance().getAllPlants()) {
            addPlantCard(plant);
        }
    }

    public Scene getScene() {
        return new Scene(root, 1000, 600);
    }

    private void addPlantCard(Plant plant) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f8f8f8;");

        ImageView image = new ImageView(new Image("https://via.placeholder.com/150"));
        image.setFitHeight(100);
        image.setFitWidth(150);
        card.getChildren().addAll(image, new Text(plant.getName()), new Text("Standort: Fensterbank"));

        Button openButton = new Button("Open");
        openButton.setOnAction(e -> {
            ScrollPane scroll = new ScrollPane(new PlantViewScreen(plant));
            scroll.setFitToWidth(true);
            SceneNavigator.switchScene(new Scene(scroll, 1000, 600));
        });
        card.getChildren().add(openButton);

        plantGrid.getChildren().add(card);
    }
}