package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import java.util.ArrayList;
import java.util.List;

/**
 * ControlInterface is the GUI panel that allows users to interact with the plant care system.
 */
public class ControlInterface {

  private final VBox root;
  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  private final Slider daySlider;
  private final Slider timeOfDaySlider;
  private final Slider weatherSlider;
  private final ComboBox<Plant> plantSelector;
  private final VBox warningBox = new VBox();

  public ControlInterface(DemoControlFacade demoControlFacade, PlantCareService plantCareService,
                          MainView mainView) {
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));
    root.setPrefWidth(300);

    Label title = new Label("Control Panel");
    title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

    Image image = new Image("plantcare/ControlInterface.png");
    ImageView imageView = new ImageView(image);
    imageView.setFitWidth(280);
    imageView.setFitHeight(250);

    daySlider = new Slider(0, 6, 0);
    daySlider.setMajorTickUnit(1);
    daySlider.setSnapToTicks(true);
    daySlider.setShowTickMarks(true);
    daySlider.setShowTickLabels(true);
    Label[] dayLabelsArr = {
            new Label("Monday"), new Label("Tuesday"), new Label("Wednesday"),
            new Label("Thursday"), new Label("Friday"), new Label("Saturday"), new Label("Sunday")
    };
    HBox dayLabels = new HBox(10, dayLabelsArr);
    VBox dayBox = new VBox(5, new Label("Weekday:"), daySlider, dayLabels);
    daySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
      demoControlFacade.setDay(days[newVal.intValue()]);
      plantCareService.simulate();
      refreshCurrentScreen();
    });

    timeOfDaySlider = new Slider(0, 2, 0);
    timeOfDaySlider.setMajorTickUnit(1);
    timeOfDaySlider.setSnapToTicks(true);
    timeOfDaySlider.setShowTickMarks(true);
    timeOfDaySlider.setShowTickLabels(true);

    Label[] timeLabelsArr = {
            new Label("Morning        "),
            new Label("    Evening          "),
            new Label("      Night")
    };

    HBox timeLabels = new HBox();
    timeLabels.setAlignment(Pos.CENTER);
    timeLabels.setSpacing(0);
    for (Label lbl : timeLabelsArr) {
      lbl.setMaxWidth(Double.MAX_VALUE);
      lbl.setAlignment(Pos.CENTER);
      HBox.setHgrow(lbl, Priority.ALWAYS);
      timeLabels.getChildren().add(lbl);
    }

    VBox timeBox = new VBox(5, new Label("Time of Day:"), timeOfDaySlider, timeLabels);
    timeOfDaySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] times = {"Morning", "Evening", "Night"};
      demoControlFacade.setTimeOfDay(times[newVal.intValue()]);
      plantCareService.simulate();
      refreshCurrentScreen();
    });

    weatherSlider = new Slider(0, 5, 2);
    weatherSlider.setMajorTickUnit(1);
    weatherSlider.setSnapToTicks(true);
    weatherSlider.setShowTickMarks(true);
    weatherSlider.setShowTickLabels(true);

    Label[] weatherLabelsArr = {
            new Label("Cloudy"),
            new Label("Raining"),
            new Label("Foggy"),
            new Label("Sunny"),
            new Label("Windy"),
            new Label("Snowing")
    };

    HBox weatherLabels = new HBox();
    weatherLabels.setPadding(new Insets(0, 5, 0, 5));
    weatherLabels.setAlignment(Pos.CENTER);
    weatherLabels.setSpacing(0);
    for (Label lbl : weatherLabelsArr) {
      HBox.setHgrow(lbl, Priority.ALWAYS);
      lbl.setMaxWidth(Double.MAX_VALUE);
      lbl.setAlignment(Pos.CENTER);
      weatherLabels.getChildren().add(lbl);
    }

    VBox weatherBox = new VBox(5, new Label("Weather:"), weatherSlider, weatherLabels);
    weatherSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      int index = newVal.intValue();
      Weather[] weathers = Weather.values();
      if (index >= 0 && index < weathers.length) {
        demoControlFacade.setWeather(weathers[index]);
      }
    });

    plantSelector = new ComboBox<>(FXCollections.observableArrayList(plantCareService.getPlants()));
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
        plantCareService.update();
        refreshCurrentScreen();
      } else {
        new Alert(Alert.AlertType.WARNING, "Please select a plant.").showAndWait();
      }
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
      demoControlFacade.reset();
      List<Plant> all = new ArrayList<>(plantCareService.getAllPlants());
      for (Plant p : all) {
        plantCareService.removePlant(p);
      }

      PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
      PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);
      PlantSpecies tulip = new PlantSpecies("Tulip", tulipCare, 15.0, 25.0, 60.0);
      PlantSpecies cactus = new PlantSpecies("Cactus", cactusCare, 20.0, 35.0, 30.0);

      Plant tulip1 = new Plant("Tulip 1", tulip, "Window");
      Plant cactus1 = new Plant("Cactus 1", cactus, "Shelf");

      plantCareService.registerPlant(tulip1, new MoistureSensor(), new TemperatureSensor());
      plantCareService.registerPlant(cactus1, new MoistureSensor(), new TemperatureSensor());

      tulip1.setImagePath("plantcare/tulip.png");
      cactus1.setImagePath("plantcare/cactus.png");

      daySlider.setValue(0);
      timeOfDaySlider.setValue(0);
      weatherSlider.setValue(2);

      plantCareService.update();
      refreshPlants();
      mainView.showPlantOverview();
    });

    Label warningTitle = new Label("⚠️ Warnungen");
    warningTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
    warningBox.setSpacing(5);

    root.getChildren().addAll(
            title, imageView, dayBox, timeBox, weatherBox,
            plantSelector, waterButton, resetButton,
            warningTitle, warningBox
    );

    refreshPlants();
  }

  public VBox getView() {
    return root;
  }

  public void refreshPlants() {
    plantSelector.getItems().setAll(plantCareService.getPlants());
  }

  public void refreshCurrentScreen() {
    MainView.ScreenType screen = mainView.getCurrentScreen();
    switch (screen) {
      case OVERVIEW -> mainView.showPlantOverview();
      case ADDPLANT -> mainView.showAddPlantForm();
      case DETAILS -> mainView.showPlantDetail(mainView.getLastPlant());
      default -> mainView.showPlantOverview();
    }

    // Zeige passende Szenario-Popups bei kritischen Zuständen
    ConditionWarningPopupHelper.showWarnings(new ArrayList<>(plantCareService.getPlants()), plantCareService);
  }

  public void updateWarnings(List<String> warnings) {
    warningBox.getChildren().clear();
    if (warnings.isEmpty()) {
      warningBox.getChildren().add(new Label("✅ Alle Pflanzen sind gesund."));
    } else {
      for (String warning : warnings) {
        warningBox.getChildren().add(new Label(warning));
      }
    }
  }
}
