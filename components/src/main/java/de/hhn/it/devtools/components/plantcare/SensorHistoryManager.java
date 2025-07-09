package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the historical moisture sensor data for individual plants.
 * Allows recording and retrieving moisture levels over time.
 */
public class SensorHistoryManager {

  /**
   * A map that associates each plant with its list of recorded moisture sensor data.
   */
  private final Map<Plant, List<SensorData>> moistureHistory = new HashMap<>();

  /**
   * Records a new moisture value for the specified plant.
   * The current timestamp is automatically attached to the value.
   *
   * @param plant the plant for which to record the moisture data
   * @param value the moisture value to be recorded
   */
  public void recordMoisture(Plant plant, double value) {
    moistureHistory.putIfAbsent(plant, new ArrayList<>());
    moistureHistory.get(plant).add(new SensorData(value));
  }

  /**
   * Retrieves the full moisture history for the specified plant.
   *
   * @param plant the plant whose moisture history is to be retrieved
   * @return a list of {@link SensorData} objects, or an empty list if no data exists
   */
  public List<SensorData> getMoistureHistory(Plant plant) {
    return moistureHistory.getOrDefault(plant, List.of());
  }
}