package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.*;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the Smart Plant Care UI.
 */
public class PlantCareApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DemoControlFacade demoControl = new DemoPlantCareUsageImpl();
        ScenarioController scenarioController = new ScenarioController();
        PlantCareService plantCareService = new PlantCareServiceImpl(scenarioController);

    // 3. Show the UI
    new MainView(primaryStage, demoControl, plantCareService);
  }

  public static void main(String[] args) {
    launch();
  }
}