package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.Weather;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

public class ControlInterface {

  private final VBox root;
  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  public ControlInterface(DemoControlFacade demoControlFacade, PlantCareService plantCareService, MainView mainView) {
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));
    root.setPrefWidth(300);

    Label title = new Label("Control Panel");
    title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

    // Add image below the title
    Image image = new Image("plantcare/ControlInterface.png");
    ImageView imageView = new ImageView(image);
    imageView.setFitWidth(280);
    imageView.setFitHeight(250);

    Slider daySlider = new Slider(0, 6, 0);
    daySlider.setMajorTickUnit(1);
    daySlider.setMinorTickCount(0);
    daySlider.setSnapToTicks(true);
    daySlider.setShowTickMarks(true);
    daySlider.setShowTickLabels(true);
    Label[] dayLabelsArr = {
      new Label("Monday"), new Label("Tuesday"), new Label("Wednesday"),
      new Label("Thursday"), new Label("Friday"), new Label("Saturday"), new Label("Sunday")
    };
    javafx.scene.layout.HBox dayLabels = new javafx.scene.layout.HBox(10, dayLabelsArr);
    VBox dayBox = new VBox(5, new Label("Wochentag:"), daySlider, dayLabels);
    daySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
      demoControlFacade.setDay(days[newVal.intValue()]);
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    Slider timeOfDaySlider = new Slider(0, 2, 0);
    timeOfDaySlider.setMajorTickUnit(1);
    timeOfDaySlider.setMinorTickCount(0);
    timeOfDaySlider.setSnapToTicks(true);
    timeOfDaySlider.setShowTickMarks(true);
    timeOfDaySlider.setShowTickLabels(true);
    Label[] timeLabelsArr = {
      new Label("Morning      "), new Label("                    Evening"), new Label("                         Night")
    };
    javafx.scene.layout.HBox timeLabels = new javafx.scene.layout.HBox(10, timeLabelsArr);
    VBox timeBox = new VBox(5, new Label("Tageszeit:"), timeOfDaySlider, timeLabels);
    timeOfDaySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] times = {"Morning", "Evening", "Night"};
      demoControlFacade.setTimeOfDay(times[newVal.intValue()]);
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    Slider weatherSlider = new Slider(0, 5, 2);
    weatherSlider.setMajorTickUnit(1);
    weatherSlider.setMinorTickCount(0);
    weatherSlider.setSnapToTicks(true);
    weatherSlider.setShowTickMarks(true);
    weatherSlider.setShowTickLabels(true);

    Label[] weatherLabelsArr = {
      new Label("Cloud"), new Label(" Rain"),
      new Label("      Fog"), new Label("      Sun"),
      new Label("        Wind"), new Label("      Snow")
    };

    javafx.scene.layout.HBox weatherLabels = new javafx.scene.layout.HBox(10, weatherLabelsArr);
    VBox weatherBox = new VBox(5, new Label("Weather:"), weatherSlider, weatherLabels);

    weatherSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      int index = newVal.intValue();
      Weather[] weathers = Weather.values();
      if (index >= 0 && index < weathers.length) {
        demoControlFacade.setWeather(weathers[index]);
      }
    });

    ComboBox<Plant> plantSelector = new ComboBox<>(
        FXCollections.observableArrayList(plantCareService.getPlants())
    );
    plantSelector.setPromptText("Select Plant");
    plantSelector.setConverter(new StringConverter<>() {
      @Override
      public String toString(Plant p) {
        return p == null ? "" : p.getName();
      }
      @Override
      public Plant fromString(String string) {
        return null;
      }
    });

    Button waterButton = new Button("Water Plant");
    waterButton.setOnAction(e -> {
      Plant selected = plantSelector.getValue();
      if (selected != null) {
        plantCareService.waterPlant(selected);
        plantCareService.simulate();
        mainView.showPlantOverview();
      } else {
        new Alert(Alert.AlertType.WARNING, "Bitte eine Pflanze auswählen.").showAndWait();
      }
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
      demoControlFacade.reset();
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    root.getChildren().addAll(title, imageView, dayBox, timeBox, weatherBox, plantSelector, waterButton, resetButton);
  }

  public VBox getView() {
    return root;
  }
}