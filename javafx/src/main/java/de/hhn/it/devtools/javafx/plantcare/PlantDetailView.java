package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantManagerSingleton;
import de.hhn.it.devtools.components.plantcare.SensorData;
import de.hhn.it.devtools.components.plantcare.SensorHistoryManager;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class PlantDetailView {
    private final VBox root = new VBox(10);
    private final SensorHistoryManager historyManager = new SensorHistoryManager();

    public PlantDetailView(Plant plant) {
        root.setPadding(new Insets(20));

        // Header mit Zurück-Button
        HBox header = new HBox(10);
        Button backButton = new Button("⬅ Go Back");
        backButton.setOnAction(e -> SceneNavigator.switchScene(new PlantOverview().getScene()));
        Text title = new Text(plant.getName().toUpperCase() + "\nLocation: Fensterbank");
        header.getChildren().addAll(backButton, title);

        // Pflanzenbild
        ImageView image = new ImageView(new Image("https://via.placeholder.com/200"));
        image.setFitHeight(150);
        image.setFitWidth(200);

        // Sensorstatus als Ampel
        HBox sensors = new HBox(20);
        sensors.setPadding(new Insets(10));
        sensors.getChildren().addAll(
                createSensorStatus("Temperature", Color.YELLOW),
                createSensorStatus("Moisture", plant.needsWatering() ? Color.RED : Color.GREEN));

        // Warnung (wenn z. B. trocken)
        Label warning = new Label();
        if (plant.needsWatering()) {
            warning.setText("⚠️ Water your plant as soon as possible!");
        } else {
            warning.setText("✅ Conditions are ideal.");
        }

        // Verlaufsgrafik
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        XYChart.Series<String, Number> data = new XYChart.Series<>();
        List<SensorData> history = historyManager.getMoistureHistory(plant);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        for (SensorData entry : history) {
            data.getData().add(new XYChart.Data<>(entry.getTimestamp().format(formatter), entry.getValue()));
        }
        chart.getData().add(data);
        chart.setTitle("Moisture History");
        chart.setMinHeight(250);

        // Pflegeanleitung
        TextArea care = new TextArea("Pflegehinweis:\n" + plant.getSpecies().getCareInstruction().getWateringIntervalDays() + "-Tage Rhythmus, min. Feuchtigkeit: " + plant.getSpecies().getCareInstruction().getMinMoisture() + "%");
        care.setWrapText(true);
        care.setEditable(false);

        // Aktionen
        HBox actions = new HBox(15);
        Button waterBtn = new Button("💧 WATER PLANT");
        waterBtn.setOnAction(e -> {
            PlantManagerSingleton.getInstance().getServiceFor(plant).waterPlant();
            SceneNavigator.switchScene(new PlantDetailView(plant).getScene());
        });
        Button removeBtn = new Button("❌ REMOVE PLANT");
        removeBtn.setOnAction(e -> {
            PlantManagerSingleton.getInstance().removePlant(plant);
            SceneNavigator.switchScene(new PlantOverview().getScene());
        });
        actions.getChildren().addAll(waterBtn, removeBtn);

        root.getChildren().addAll(header, image, sensors, warning, chart, care, actions);
    }

    private VBox createSensorStatus(String label, Color color) {
        Circle circle = new Circle(10);
        circle.setStroke(Color.BLACK);
        circle.setFill(color);
        Label title = new Label(label);
        VBox box = new VBox(5, circle, title);
        return box;
    }

    public Scene getScene() {
        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        return new Scene(scroll, 800, 600);
    }
}
