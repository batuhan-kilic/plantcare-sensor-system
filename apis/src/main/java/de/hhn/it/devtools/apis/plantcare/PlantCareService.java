package de.hhn.it.devtools.apis.plantcare;

import java.util.List;
import java.util.Set;

/**
 * Facade for managing and monitoring plants
 */

public interface PlantCareService {

  /**
   * Registers a plant for monitoring.
   *
   * @param plant       the plant to monitor
   * @param moisture    configuration for the moisture sensor
   * @param temperature configuration for the temperature sensor
   */
  void registerPlant(Plant plant, Sensor moisture, Sensor temperature);

  /**
   * Returns the simulated sensor data for a plant.
   *
   * @param plant the requested plant
   * @return      the current condition of the plant
   */
  PlantCondition getCurrentCondition(Plant plant);

  /**
   * Checks whether the condition falls within the ideal ranges.
   *
   * @param current the current sensor data
   * @param ideal   the ideal environmental conditions
   * @return        true if the plant is healthy; false otherwise
   */
  boolean isHealthy(PlantCondition current, IdealCondition ideal);

  /**
   * Returns a list of warning messages when values are outside the ideal ranges.
   *
   * @param current the current sensor data
   * @param ideal   the ideal environmental conditions
   * @return        a list of warning messages
   */
  List<String> getWarnings(PlantCondition current, IdealCondition ideal);

  /**
   * Returns a list of care tips for a specific plant.
   *
   * @param plant the requested plant
   * @return      a list of plant care tips
   */
  List<String> getCareTips(Plant plant);

  /**
   * Simulates the passing of one hour.
   */
  void simulate();

  /**
   * Simulates watering a plant.
   *
   * @param plant Plant to be watered.
   */
  void waterPlant(Plant plant);

    Set<Plant> getPlants();

    /**
     * Returns all registered plants.
     *
     * @return a set of all plants
     */
    Set<Plant> getAllPlants();
}
