package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.Weather;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;

import java.util.Arrays;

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
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    ComboBox<String> daySlider = new ComboBox<>();
    daySlider.getItems().addAll("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag");
    daySlider.setValue("Montag");
    daySlider.setOnAction(e -> {
      demoControlFacade.setDay(daySlider.getValue());
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    ComboBox<String> timeOfDaySlider = new ComboBox<>();
    timeOfDaySlider.getItems().addAll("Morgens", "Mittags", "Abends");
    timeOfDaySlider.setValue("Morgens");
    timeOfDaySlider.setOnAction(e -> {
      demoControlFacade.setTimeOfDay(timeOfDaySlider.getValue());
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
      new Label("Cloud"), new Label("Rain"),
      new Label("Fog"), new Label("Sun"),
      new Label("Wind"), new Label("Snow")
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

    Button waterButton = new Button("Water All Plants");
    waterButton.setOnAction(e -> {
      demoControlFacade.water();
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
      demoControlFacade.reset();
      plantCareService.simulate();
      mainView.showPlantOverview();
    });

    root.getChildren().addAll(title, daySlider, timeOfDaySlider, weatherBox, waterButton, resetButton);
  }

  public VBox getView() {
    return root;
  }
}