package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantConditionListener;
import de.hhn.it.devtools.components.plantcare.PlantConditionMonitoringService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.scene.control.Alert;

public class ConditionWarningPopupHelper implements PlantConditionListener {

  private static final Map<String, AlertRecord> lastAlerts = new HashMap<>();
  private static final long ALERT_DELAY_MS = 7500;

  private record AlertRecord(String message, long timestamp) {}

  @Override
  public void onConditionAlert(Plant plant, String message) {
    long now = System.currentTimeMillis();
    String plantId = plant.getName();

    AlertRecord previous = lastAlerts.get(plantId);
    boolean shouldAlert = previous == null || !previous.message().equals(message)
        || (now - previous.timestamp()) > ALERT_DELAY_MS;

    if (shouldAlert) {
      lastAlerts.put(plantId, new AlertRecord(message, now));
      String title = "⚠ " + plant.getName() + " Alert";

      Platform.runLater(() -> {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
      });
    }
  }
  public static void showWarnings(List<Plant> plants, PlantCareService service) {
    ConditionWarningPopupHelper popupHelper = new ConditionWarningPopupHelper();
    PlantConditionMonitoringService monitoringService = new PlantConditionMonitoringService(service);
    monitoringService.addListener(popupHelper);
    monitoringService.checkPlantConditions(plants);
  }
}