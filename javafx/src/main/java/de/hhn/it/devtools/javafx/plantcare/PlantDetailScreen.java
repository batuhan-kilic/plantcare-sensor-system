package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class PlantDetailScreen {

    private final VBox root;
    private final PlantCareService service;
    private final MainView mainView;

    public PlantDetailScreen(PlantCareService service, String plantName, MainView mainView) {
        this.service = service;
        this.mainView = mainView;

        root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);

        Optional<Plant> opt = service.getPlants().stream()
                .filter(p -> p.getName().equalsIgnoreCase(plantName))
                .findFirst();
        if (opt.isEmpty()) {
            root.getChildren().add(new Label("Plant not found."));
            return;
        }

        Plant plant = opt.get();
        PlantSpecies sp = plant.getSpecies();
        PlantCondition cur = service.getCurrentCondition(plant);

        // --- HEADER ---
        Label nameLabel = new Label(plant.getName().toUpperCase());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        Label locLabel = new Label("Location: " + plant.getLocation());
        VBox headerBox = new VBox(5, nameLabel, locLabel);
        headerBox.setAlignment(Pos.CENTER);

        // --- STATUS GRID ---
        // links ein graues Rechteck als Platzhalter fürs Bild
        Rectangle placeholder = new Rectangle(200, 150, Color.LIGHTGRAY);
        placeholder.setArcWidth(10);
        placeholder.setArcHeight(10);

        HBox statusBox = new HBox(40);
        statusBox.setAlignment(Pos.CENTER);
        statusBox.getChildren().addAll(
                createStatusColumn("Temperature", Color.YELLOW, 1),
                createStatusColumn("Moisture", Color.RED, 0),
                createStatusColumn("Light", Color.LIME, 2)
        );

        HBox detailBox = new HBox(40, placeholder, statusBox);
        detailBox.setAlignment(Pos.CENTER);

        // --- ADVICE BANNER ---
        Label advice = new Label(
                service.getCareTips(plant).stream().findFirst().orElse("")
        );
        advice.setWrapText(true);
        advice.setStyle("-fx-background-color: lightgray; -fx-padding: 10;");
        advice.setMaxWidth(600);

        // --- MOISTURE CHART & LAST UPDATE ---
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        xAxis.setLabel("");
        yAxis.setLabel("% Moisture");
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("3d ago", 60));
        series.getData().add(new XYChart.Data<>("2.5d ago", 55));
        series.getData().add(new XYChart.Data<>("2d ago", 50));
        series.getData().add(new XYChart.Data<>("1.5d ago", 45));
        series.getData().add(new XYChart.Data<>("1d ago", 40));
        series.getData().add(new XYChart.Data<>("0.5d ago", 35));
        series.getData().add(new XYChart.Data<>("Now", cur.moisture()));
        chart.getData().add(series);
        chart.setPrefHeight(200);

        Label updated = new Label("Last Update: " +
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'")
                )
        );
        updated.setFont(Font.font(12));

        HBox chartBox = new HBox(20, chart, updated);
        chartBox.setAlignment(Pos.CENTER_LEFT);

        // --- IDEAL CONDITION CARDS ---
        HBox idealBox = new HBox(20);
        idealBox.setAlignment(Pos.CENTER);
        idealBox.setPadding(new Insets(10));
        idealBox.setStyle("-fx-background-color: lightgray;");
        idealBox.getChildren().addAll(
                createIdealCard("Ideal Temperature:", sp.getMinIdealTemperature()
                        + " - " + sp.getMaxIdealTemperature() + "°C"),
                createIdealCard("Ideal Moisture:", sp.getIdealMoisture() + "%"),
                createIdealCard("Ideal Light:", "6h of light a day")
        );

        // --- CARE INSTRUCTIONS ---
        VBox careBox = new VBox(10);
        careBox.setPadding(new Insets(10));
        careBox.setStyle("-fx-background-color: lightgray;");
        Label careTitle = new Label("Pflegeanleitung für "
                + sp.getName() + " im " + plant.getLocation());
        careTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        TextArea careText = new TextArea(String.join("\n\n", service.getCareTips(plant)));
        careText.setWrapText(true);
        careText.setEditable(false);
        careText.setPrefRowCount(6);
        careBox.getChildren().addAll(careTitle, careText);

        // --- ACTION BUTTONS ---
        Button editBtn = new Button("EDIT CARE INSTRUCTIONS");
        editBtn.setStyle("-fx-background-color: #333; -fx-text-fill: white;");
        editBtn.setOnAction(e -> {
            // TODO: Dialog zum Bearbeiten
        });
        Button removeBtn = new Button("REMOVE PLANT");
        removeBtn.setStyle(
                "-fx-background-color: red; -fx-text-fill: white; -fx-font-size: 16px;"
        );
        removeBtn.setOnAction(e -> mainView.showPlantOverview());

        HBox btnBox = new HBox(20, editBtn, removeBtn);
        btnBox.setAlignment(Pos.CENTER);

        // ALLE ELEMENTE ZUSAMMEN
        root.getChildren().addAll(
                headerBox,
                detailBox,
                advice,
                chartBox,
                idealBox,
                careBox,
                btnBox
        );
    }

    private VBox createStatusColumn(String label, Color highlight, int highlightIndex) {
        VBox col = new VBox(5);
        col.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            Circle c = new Circle(10, i == highlightIndex ? highlight : Color.WHITE);
            c.setStroke(Color.BLACK);
            col.getChildren().add(c);
        }
        Label lbl = new Label(label);
        col.getChildren().add(lbl);
        return col;
    }

    private VBox createIdealCard(String title, String value) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: gray; -fx-padding: 10;");
        Label t = new Label(title);
        Label v = new Label(value);
        card.getChildren().addAll(t, v);
        return card;
    }

    public VBox getView() {
        return root;
    }
}
