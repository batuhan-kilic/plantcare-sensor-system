package de.hhn.it.devtools.apis.plantcare;

import java.util.List;
import java.util.Set;

/**
 * The PlantCareService provides an API to manage plants, simulate environmental changes,
 * and retrieve information and warnings about the plants.
 */
public interface PlantCareService {

  /**
   * Registers a plant and its associated sensors with the service.
   *
   * @param plant       the plant to register
   * @param moisture    the moisture sensor for the plant
   * @param temperature the temperature sensor for the plant
   */
  void registerPlant(Plant plant, Sensor moisture, Sensor temperature);

  /**
   * Retrieves the current environmental conditions for a specific plant.
   *
   * @param plant the plant to check
   * @return the current conditions (temperature and moisture)
   */
  PlantCondition getCurrentCondition(Plant plant);

  /**
   * Checks if the plant's current condition is within its ideal range.
   *
   * @param current the current condition
   * @param ideal   the ideal condition range for the plant species
   * @return true if healthy, false otherwise
   */
  boolean isHealthy(PlantCondition current, IdealCondition ideal);

  /**
   * Generates a list of warning messages for a plant based on its current and ideal conditions.
   *
   * @param current the current condition
   * @param ideal   the ideal condition range
   * @return a list of warning strings
   */
  List<String> getWarnings(PlantCondition current, IdealCondition ideal);

  /**
   * Generates a list of care tips for a plant based on its current condition and last watering time.
   *
   * @param plant the plant to generate tips for
   * @return a list of care tips strings
   */
  List<String> getCareTips(Plant plant);

  /**
   * Simulates the passage of time and applies environmental changes to all plants.
   */
  void simulate();

  /**
   * Waters a specific plant, setting its moisture level to its ideal level.
   *
   * @param plant the plant to water
   */
  void waterPlant(Plant plant);

  /**
   * Waters a specific plant to a specific moisture value.
   *
   * @param plant the plant to water
   * @param value the target moisture level
   */
  void waterPlantTo(Plant plant, Integer value);

  /**
   * Removes a plant from the service.
   *
   * @param plant the plant to remove
   */
  void removePlant(Plant plant);

  /**
   * Updates the custom care instructions for a plant.
   *
   * @param plant        the plant to update
   * @param instructions the new custom instructions
   */
  void updateCareInstructions(Plant plant, String instructions);

  /**
   * Retrieves all plants managed by the service.
   *
   * @return a set of all managed plants
   */
  Set<Plant> getAllPlants();

  /**
   * Alias for getAllPlants() to support legacy UI code.
   *
   * @return a set of all plants
   */
  default Set<Plant> getPlants() {
    return getAllPlants();
  }

  /**
   * Alias for simulate() for compatibility.
   */
  void update();

  /**
   * Gets the custom care instructions for a specific plant.
   *
   * @param plant the plant to get instructions for
   * @return the custom instructions string
   */
  String getCustomCareInstructions(Plant plant);

  /**
   * Registers a PlantWarningListener to be notified of warnings.
   * This is the new method to decouple UI updates from the simulation logic.
   *
   * @param listener the listener to register
   */
  void registerPlantWarningListener(PlantWarningListener listener);
}
