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

/**
 * Zeigt Pflanzendetails basierend auf einem Plant-Objekt.
 */
public class PlantViewScreen extends HBox {

  private Plant plant;
  private static PlantViewScreen currentInstance;

  public PlantViewScreen(Plant plant) {
    this.plant = plant;
    currentInstance = this;

    setSpacing(20);
    setPadding(new Insets(20));

    // ==== LINKE SEITE ====
    VBox leftPane = new VBox(15);
    leftPane.setPrefWidth(600);

    Label name = new Label(plant.getName().toUpperCase());
    name.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
    Label location = new Label("Location: " + plant.getLocation());

    ImageView image =
        new ImageView(new Image("file:src/main/resources/tulpe.jpg", 300, 180, true, true));

    HBox ampeln = new HBox(30,
        createAmpel("Temperature", Color.YELLOW),
        createAmpel("Moisture", Color.RED),
        createAmpel("Light", Color.GREEN)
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

    // ==== RECHTE SEITE ====
    VBox rightPane = new VBox(15);
    rightPane.setPrefWidth(450);

    Label controlsTitle = new Label("PLANT CONTROLS");
    controlsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

    HBox buttonsTop = new HBox(10);
    Button backButton = new Button("⬅ GO BACK");
    backButton.setOnAction(e -> SceneNavigator.switchScene(new PlantOverview().getScene()));
    Button removeButton = new Button("❌ REMOVE PLANT");
    buttonsTop.getChildren().addAll(backButton, removeButton);

    Button waterButton = new Button("💧 WATER PLANT");
    waterButton.setMaxWidth(Double.MAX_VALUE);

    GridPane ideal = new GridPane();
    ideal.setHgap(10);
    ideal.setVgap(10);
    ideal.add(new Label("Ideal Temperature:"), 0, 0);
    ideal.add(new Label(plant.getSpecies().getIdealTemperature()), 1, 0);
    ideal.add(new Label("Ideal Moisture:"), 0, 1);
    ideal.add(new Label(plant.getSpecies().getIdealMoisture()), 1, 1);
    ideal.add(new Label("Ideal Light:"), 0, 2);
    ideal.add(new Label(plant.getSpecies().getIdealLight()), 1, 2);

    TextArea pflegeText = new TextArea("💧 Pflegehinweise kommen noch ...");
    pflegeText.setWrapText(true);
    pflegeText.setEditable(false);
    pflegeText.setPrefRowCount(8);

    rightPane.getChildren().addAll(controlsTitle, buttonsTop, waterButton, ideal, pflegeText);
    rightPane.setAlignment(Pos.TOP_LEFT);

    getChildren().addAll(leftPane, rightPane);
  }

  private VBox createAmpel(String label, Color color) {
    Circle circle = new Circle(15, color);
    Label l = new Label(label);
    VBox box = new VBox(5, circle, l);
    box.setAlignment(Pos.CENTER);
    return box;
  }

  public void setWeatherCondition(int i) {
  }

  public void setTimeOfDay(int i) {
  }

  public static PlantViewScreen getCurrentInstance() {
    return currentInstance;
  }

  public String getPlantName() {
    return plant.getName();
  }
}
