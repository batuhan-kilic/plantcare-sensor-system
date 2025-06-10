package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PlantViewScreen extends HBox {

  private Plant plant;

  public PlantViewScreen(Plant plant) {
    this.plant = plant;

    setSpacing(20);
    setPadding(new Insets(20));

    // LINKE SEITE
    VBox leftPane = new VBox(15);
    leftPane.setPrefWidth(600);

    Label name = new Label(plant.getName().toUpperCase());
    name.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
    Label location = new Label("Location: " + plant.getLocation());

    ImageView image = new ImageView(new Image("file:src/main/resources/tulpe.jpg", 300, 180, true, true));

    HBox ampeln = new HBox(30,
        createAmpel("Temperature", Color.YELLOW),
        createAmpel("Moisture", Color.RED)
    );
    ampeln.setAlignment(Pos.CENTER);

    Label warning = new Label("⚠️ Pflegehinweis: Standort prüfen oder gießen!");
    warning.setStyle("-fx-background-color: lightgray; -fx-padding: 10;");

    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();
    BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
    chart.setTitle("Sensorverlauf");
    xAxis.setLabel("Zeit");
    yAxis.setLabel("Wert");
    chart.setPrefHeight(250);

    XYChart.Series<String, Number> moistureSeries = new XYChart.Series<>();
    moistureSeries.setName("Moisture");
    moistureSeries.getData().add(new XYChart.Data<>("Heute", 45));
    chart.getData().add(moistureSeries);

    leftPane.getChildren().addAll(name, location, image, ampeln, warning, chart);
    getChildren().add(leftPane);
  }

  private VBox createAmpel(String title, Color color) {
    VBox vbox = new VBox(5);
    vbox.setAlignment(Pos.CENTER);
    Circle circle = new Circle(15, color);
    Label label = new Label(title);
    vbox.getChildren().addAll(circle, label);
    return vbox;
  }
}
