package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainUI extends Application {
  @Override
  public void start(Stage primaryStage) {
    primaryStage.setTitle("PlantCare Overview");
    SceneNavigator.setStage(primaryStage);
    SceneNavigator.switchScene(new PlantOverview().getScene());
    primaryStage.show();

    try {
      FXMLLoader controlLoader = new FXMLLoader(
          getClass().getResource("/fxml/plantcare/ControlInterfaceScreen.fxml")
      );
      Parent controlRoot = controlLoader.load();
      ControlInterfaceScreen controlController = controlLoader.getController();

      Stage controlStage = new Stage();
      controlStage.setTitle("Control Interface");
      controlStage.setScene(new Scene(controlRoot));

      controlStage.setX(primaryStage.getX() + primaryStage.getWidth() + 20);
      controlStage.setY(primaryStage.getY());
      controlStage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}