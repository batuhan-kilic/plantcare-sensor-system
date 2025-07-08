package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.Weather;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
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

    ComboBox<Weather> weatherBox = new ComboBox<>();
    weatherBox.getItems().addAll(Arrays.asList(Weather.values()));
    weatherBox.setValue(demoControlFacade.getCurrentWeather());
    weatherBox.setOnAction(e -> demoControlFacade.setWeather(weatherBox.getValue()));

    Button skipButton = new Button("Skip 1 Hour");
    skipButton.setOnAction(e -> {
      demoControlFacade.skipHours(1);
      plantCareService.simulate();
      mainView.showPlantOverview();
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

    root.getChildren().addAll(title, weatherBox, skipButton, waterButton, resetButton);
  }

  public VBox getView() {
    return root;
  }
}