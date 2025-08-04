package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantWarningListener;
import de.hhn.it.devtools.components.plantcare.PlantConditionMonitoringService;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConditionWarningPopupHelper implements PlantWarningListener {

  private static final long ALERT_COOLDOWN_MS = 10000;
  private static final Logger log = LoggerFactory.getLogger(ConditionWarningPopupHelper.class);

  private record AlertRecord(List<String> warnings, long timestamp) {
  }

  private final Map<String, AlertRecord> lastAlerts = new HashMap<>();

  /**
   * This method is called by the PlantCareService whenever a plant's condition
   * might have triggered an alert.
   *
   * @param plant    the plant that is affected
   * @param warnings the list of generated alert messages for the plant
   */
  @Override
  public void onWarning(Plant plant, List<String> warnings) {
    String plantId = plant.getName();
    long now = System.currentTimeMillis();

    AlertRecord previous = lastAlerts.get(plantId);

    if (previous == null) {
      if (!warnings.isEmpty()) {
        lastAlerts.put(plantId, new AlertRecord(warnings, now));
        log.info("Displaying alert for plant '{}': {}", plant.getName(), warnings);
        showPopup(plant, warnings);
      }
    }

    boolean hasNewContent = !previous.warnings().equals(warnings);
    boolean cooldownElapsed = (now - previous.timestamp()) > ALERT_COOLDOWN_MS;

    if (hasNewContent || cooldownElapsed) {
      lastAlerts.put(plantId, new AlertRecord(warnings, now));

      if (!warnings.isEmpty()) {
        showPopup(plant, warnings);
        log.info("Displaying alert for plant '{}': {}", plant.getName(), warnings);
      } else {
        log.debug(
            "Alert for plant '{}' suppressed. Reason: state unchanged and cooldown not elapsed.",
            plant.getName());
      }
    }
  }

  /**
   * Helper method to display the alert pop-up on the JavaFX Application Thread.
   *
   * @param plant    The plant the alert is for.
   * @param warnings The messages to display.
   */
  private void showPopup(Plant plant, List<String> warnings) {
    Platform.runLater(() -> {
      Alert alert = new Alert(Alert.AlertType.WARNING);
      alert.setTitle("⚠ " + plant.getName() + " Alert");
      alert.setHeaderText("Alert for " + plant.getName());

      alert.setContentText(String.join("\n", warnings));

      alert.show();
    });
  }
}