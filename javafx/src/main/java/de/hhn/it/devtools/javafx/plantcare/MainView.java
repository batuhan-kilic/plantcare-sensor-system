package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainView {

  private final BorderPane root;
  private final ControlInterface controlInterface;
  private final Stage primaryStage;

  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;

  public MainView(Stage primaryStage, DemoControlFacade demoControlFacade, PlantCareService plantCareService) {
    this.primaryStage = primaryStage;
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;

    this.root = new BorderPane();
    this.controlInterface = new ControlInterface(demoControlFacade, plantCareService, this);

    root.setRight(controlInterface.getView());

    showPlantOverview();

    Scene scene = new Scene(root, 1200, 800);
    primaryStage.setScene(scene);
    primaryStage.setTitle("Smart Plant Care System");
    primaryStage.show();
  }

  public void showPlantOverview() {
    PlantOverviewScreen overview = new PlantOverviewScreen(plantCareService, this);
    root.setCenter(overview.getView());
    controlInterface.refreshPlants();
  }

  public void showAddPlantForm() {
    AddPlantScreen addPlantScreen = new AddPlantScreen(plantCareService, this);
    root.setCenter(addPlantScreen.getView());
    controlInterface.refreshPlants();
  }

  public void showPlantDetail(String plantName) {
    PlantDetailScreen detailScreen = new PlantDetailScreen(plantCareService, plantName, this);
    root.setCenter(detailScreen.getView());
    controlInterface.refreshPlants();
  }
}