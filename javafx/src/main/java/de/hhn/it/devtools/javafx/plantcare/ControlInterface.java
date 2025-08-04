package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.PlantWarningListener;
import de.hhn.it.devtools.apis.plantcare.Weather;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * ControlInterface is the GUI panel that allows users to interact with the plant care system.
 * It provides controls for selecting a plant, setting environmental parameters (day, time, weather),
 * and triggering actions such as watering the selected plant or resetting the simulation.
 * This class now implements the PlantWarningListener interface to receive warnings
 * directly from the PlantCareService, decoupling UI updates from the simulation logic.
 * The simulation logic is now run asynchronously to prevent blocking the UI thread.
 * This version correctly handles UI updates and displays warning pop-ups only
 * when the warning state for a plant changes. All pop-up and warning messages are in English.
 * The warning display is now more compact and uses a ScrollPane to prevent content from being cut off.
 */
public class ControlInterface implements PlantWarningListener {

  private static final Logger log = LoggerFactory.getLogger(ControlInterface.class);

  private final VBox root;
  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  private final Slider daySlider;
  private final Slider timeOfDaySlider;
  private final Slider weatherSlider;

  private final ComboBox<Plant> plantSelector;
  private final VBox warningBox = new VBox();

  // Stores the last list of warnings for each plant to prevent constant pop-ups for the same issue.
  private final Map<Plant, List<String>> lastWarningsMap = new HashMap<>();

  /**
   * Constructs a ControlInterface instance.
   *
   * @param demoControlFacade the facade to control demo environment variables like day and weather
   * @param plantCareService  the service managing plant data and actions
   * @param mainView          the main view to update after interactions
   */
  public ControlInterface(DemoControlFacade demoControlFacade, PlantCareService plantCareService,
                          MainView mainView) {
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;
    this.mainView = mainView;
    // Register this class as a listener for plant warnings
    this.plantCareService.registerPlantWarningListener(this);

    root = new VBox(15);
    root.setPadding(new Insets(20));
    root.setPrefWidth(300);

    Label title = new Label("Control Panel");
    title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

    root.getChildren().add(title);

    daySlider = new Slider(0, 6, 0);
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
    VBox dayBox = new VBox(5, new Label("Weekday:"), daySlider, dayLabels);
    daySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] days =
          {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
      demoControlFacade.setDay(days[newVal.intValue()]);
      runSimulationAsync(); // Call async simulation
    });

    timeOfDaySlider = new Slider(0, 2, 0);
    timeOfDaySlider.setMajorTickUnit(1);
    timeOfDaySlider.setMinorTickCount(0);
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

    VBox timeBox = new VBox(5,
        new Label("Time of Day:"),
        timeOfDaySlider,
        timeLabels
    );

    timeOfDaySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] times = {"Morning", "Evening", "Night"};
      demoControlFacade.setTimeOfDay(times[newVal.intValue()]);
      runSimulationAsync(); // Call async simulation
    });

    weatherSlider = new Slider(0, 5, 2);
    weatherSlider.setMajorTickUnit(1);
    weatherSlider.setMinorTickCount(0);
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

    VBox weatherBox = new VBox(5,
        new Label("Weather:"),
        weatherSlider,
        weatherLabels
    );

    weatherSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      int index = newVal.intValue();
      Weather[] weathers = Weather.values();
      if (index >= 0 && index < weathers.length) {
        demoControlFacade.setWeather(weathers[index]);
        runSimulationAsync(); // Call async simulation
      }
    });

    plantSelector = new ComboBox<>(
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
        // Run watering logic in a task to avoid blocking the UI
        new Thread(() -> {
          if (selected.needsWatering()) {
            plantCareService.waterPlant(selected);
          } else {
            plantCareService.waterPlantTo(selected, (int) (selected.getMoistureLevel() + 20));
          }
          // After watering, run the simulation
          runSimulationAsync();
        }).start();
      } else {
        new Alert(AlertType.WARNING, "Please select a plant.").showAndWait();
      }
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
      // It's fine to run this on the UI thread as it's not a long-running task
      demoControlFacade.reset();
      List<Plant> all = new ArrayList<>(plantCareService.getAllPlants());
      for (Plant p : all) {
        plantCareService.removePlant(p);
      }
      lastWarningsMap.clear();

      PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
      PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);
      PlantSpecies tulip = new PlantSpecies("Tulip", tulipCare, 15.0, 25.0, 60.0);
      PlantSpecies cactus = new PlantSpecies("Cactus", cactusCare, 20.0, 35.0, 30.0);

      Plant tulip1 = new Plant("Tulip 1", tulip, "Window");
      Plant cactus1 = new Plant("Cactus 1", cactus, "Shelf");

      MoistureSensor tuilipMoistureSensor = new MoistureSensor();
      MoistureSensor cactusMoistureSensor = new MoistureSensor();

      plantCareService.registerPlant(tulip1, tuilipMoistureSensor, new TemperatureSensor());
      plantCareService.registerPlant(cactus1, cactusMoistureSensor, new TemperatureSensor());

      tulip1.setMoistureLevel(60.0);
      cactus1.setMoistureLevel(30.0);

      tuilipMoistureSensor.setCurrentMoisture(60.0);
      cactusMoistureSensor.setCurrentMoisture(30.0);

      tulip1.setImagePath("plantcare/tulip.png");
      cactus1.setImagePath("plantcare/cactus.png");

      daySlider.setValue(0);
      timeOfDaySlider.setValue(0);
      weatherSlider.setValue(2);

      runSimulationAsync(); // Call async simulation after reset
      refreshPlants(); // This is okay, as it updates the ComboBox, not the whole screen
      mainView.showPlantOverview();
    });

    Label warningTitle = new Label("Warnings");
    warningTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
    warningBox.setSpacing(5);

    // Create a ScrollPane to contain the warnings for a more compact view
    ScrollPane warningScrollPane = new ScrollPane();
    warningScrollPane.setContent(warningBox);
    warningScrollPane.setFitToWidth(true);
    warningScrollPane.setPrefHeight(100); // Fixed height for a compact look
    warningScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    root.getChildren()
        .addAll(dayBox, timeBox, weatherBox, plantSelector, waterButton,
            resetButton, warningTitle, warningScrollPane); // Use the ScrollPane here
    refreshPlants();
  }

  /**
   * Returns the root VBox that contains all control elements.
   *
   * @return the main container VBox for the control interface
   */
  public VBox getView() {
    return root;
  }

  /**
   * Refreshes the list of plants in the plant selector ComboBox.
   * This is a targeted UI update and is acceptable.
   */
  public void refreshPlants() {
    plantSelector.getItems().setAll(plantCareService.getPlants());
  }

  /**
   * This method is called by the service to provide updated warnings.
   * It's the new, decoupled way to update the warning box in the UI.
   * It now also shows a popup for warnings, but only when the warning state changes.
   *
   * @param plant the plant for which the warnings are generated
   * @param warnings the list of warning text lines
   */
  @Override
  public void onWarning(Plant plant, List<String> warnings) {
    // Use Platform.runLater to ensure UI updates happen on the JavaFX Application Thread
    Platform.runLater(() -> {
      // Get the last warnings for this specific plant, defaulting to an empty list
      List<String> lastWarningsForPlant = lastWarningsMap.getOrDefault(plant, Collections.emptyList());

      // Check if the warnings for this plant have changed
      boolean warningsChanged = !lastWarningsForPlant.equals(warnings);

      // Only show a popup if the warnings have changed and there are actual warnings
      if (warningsChanged && !warnings.isEmpty()) {
        showWarningPopup(plant, warnings);
      }

      // Update the warnings in our map for this specific plant
      lastWarningsMap.put(plant, new ArrayList<>(warnings));

      // Refresh the entire warning box in the UI based on all plants
      refreshWarningBox();

      // Refresh the main view
      mainView.refreshCurrentScreen();
    });
  }

  /**
   * Refreshes the warning box in the UI by iterating through the warnings of all
   * registered plants. The display is now more compact.
   */
  private void refreshWarningBox() {
    warningBox.getChildren().clear();
    boolean allHealthy = true;
    for (Map.Entry<Plant, List<String>> entry : lastWarningsMap.entrySet()) {
      if (!entry.getValue().isEmpty()) {
        allHealthy = false;
        // Build a single, compact string for all warnings for this plant
        String plantName = entry.getKey().getName();
        String compactWarnings = String.join(", ", entry.getValue());

        Label warningLabel = new Label("Warnings for " + plantName + ": " + compactWarnings);
        warningLabel.setStyle("-fx-text-fill: #e85f5f; -fx-font-weight: bold;"); // Add some styling
        warningLabel.setWrapText(true); // Allow text to wrap if necessary
        warningBox.getChildren().add(warningLabel);
      }
    }
    if (allHealthy) {
      Label healthyLabel = new Label("All plants are healthy.");
      warningBox.getChildren().add(healthyLabel);
    }
  }

  /**
   * Shows an Alert popup for a specific plant's warnings.
   *
   * @param plant The plant with warnings.
   * @param warnings The list of warnings.
   */
  private void showWarningPopup(Plant plant, List<String> warnings) {
    Alert alert = new Alert(AlertType.WARNING);
    alert.setTitle("Plant Warning for " + plant.getName());
    alert.setHeaderText(null);
    alert.setContentText(String.join("\n", warnings));
    alert.showAndWait();
  }


  /**
   * Runs the simulation asynchronously in a background thread.
   * This prevents the UI from freezing and allows for instant updates.
   */
  private void runSimulationAsync() {
    Task<Void> simulationTask = new Task<>() {
      @Override
      protected Void call() {
        plantCareService.simulate();
        return null;
      }
    };
    new Thread(simulationTask).start();
  }
}
