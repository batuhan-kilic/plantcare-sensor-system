package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.IdealCondition;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.Sensor;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Implementation of the {@link PlantCareService} interface.
 */
public class PlantCareServiceImpl implements PlantCareService {

  /**
   * Private inner class to bundle the sensors belonging to a plant.
   */
  private static class ManagedPlant {
    final MoistureSensor moistureSensor;
    final TemperatureSensor temperatureSensor;
    LocalDateTime lastWatered;

    /**
     * Constructs a managed plant container with moisture and temperature sensors.
     *
     * @param moisture    the moisture sensor assigned to the plant
     * @param temperature the temperature sensor assigned to the plant
     */
    ManagedPlant(Sensor moisture, Sensor temperature) {
      this.moistureSensor = (MoistureSensor) Objects.requireNonNull(moisture);
      this.temperatureSensor = (TemperatureSensor) Objects.requireNonNull(temperature);
      this.lastWatered = LocalDateTime.now();
    }
  }

  private final Map<Plant, ManagedPlant> managedPlants;
  private final SensorHistoryManager historyManager;

  /**
   * Constructs the PlantCareServiceImpl with initialized sensor maps and history manager.
   */
  public PlantCareServiceImpl() {
    this.managedPlants = new HashMap<>();
    this.historyManager = new SensorHistoryManager();
  }

  /**
   * Registers a new plant along with its sensors for monitoring.
   *
   * @param plant       the plant to monitor
   * @param moisture    the moisture sensor assigned to the plant
   * @param temperature the temperature sensor assigned to the plant
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
  }

  /**
   * Returns the simulated sensor data for a plant.
   *
   * @param plant the plant to inspect
   * @return the current condition of the plant
   */
  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);

    double currentMoisture = managedPlant.moistureSensor.getCurrentMoisture();
    double currentTemp = managedPlant.temperatureSensor.getCurrentTemperature();

    return new PlantCondition(currentTemp, currentMoisture);
  }

  /**
   * Checks whether the condition falls within the ideal ranges.
   *
   * @param current the current sensor data
   * @param ideal   the ideal environmental conditions
   * @return true if the plant is healthy; false otherwise
   */
  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Returns a list of warning messages when values are outside the ideal ranges.
   *
   * @param current the current sensor data
   * @param ideal   the ideal environmental conditions
   * @return a list of warning messages
   */
  @Override
  public List<String> getWarnings(PlantCondition current, IdealCondition ideal) {
    List<String> warnings = new ArrayList<>();

    if (current.temperature() < ideal.minTemperature()) {
      warnings.add("Temperature is too low.");
    }
    if (current.temperature() > ideal.maxTemperature()) {
      warnings.add("Temperature is too high.");
    }
    if (current.moisture() < ideal.idealMoisture() - 10) {
      warnings.add("Soil moisture is too low.");
    }
    if (current.moisture() > ideal.idealMoisture() + 10) {
      warnings.add("Soil moisture is too high.");
    }
    return warnings;
  }

  /**
   * Provides care tips based on the current condition of the plant.
   *
   * @param plant the plant to assess
   * @return a list of care recommendations
   */
  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    List<String> warnings = getWarnings(current, ideal);
    List<String> tips = new ArrayList<>();

    for (String warning : warnings) {
      if (warning.contains("Soil moisture is too low")) {
        tips.add("Water the plant.");
      }
      if (warning.contains("Soil moisture is too high")) {
        tips.add("Avoid overwatering. Let the soil dry out.");
      }
      if (warning.contains("Temperature is too low")) {
        tips.add("Move the plant to a warmer spot.");
      }
      if (warning.contains("Temperature is too high")) {
        tips.add("Move the plant to a cooler location.");
      }
    }

    PlantCareInstruction instructions = plant.getSpecies().getCareInstruction();
    long wateringInterval = instructions.getWateringIntervalDays();
    long daysSinceLastWatering = ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "It has been %d days since the last watering (recommended: %d days). Consider checking the moisture.",
          daysSinceLastWatering,
          wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("All good! No special actions required.");
    }
    return tips;
  }

  /**
   * Simulates a single time step by generating new sensor data and recording it.
   */
  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      double newMoisture = managedPlant.moistureSensor.generateData();
      plant.setMoistureLevel(newMoisture);
      historyManager.recordMoisture(plant, newMoisture);

      double newTemp = managedPlant.temperatureSensor.generateData();
      // Optionally: plant.setTemperature(newTemp);
    }
  }

  /**
   * Returns the historical moisture data for the given plant.
   *
   * @param plant the plant to retrieve data for
   * @return a list of recorded moisture sensor values
   */
  public List<SensorData> getMoistureHistory(Plant plant) {
    return historyManager.getMoistureHistory(plant);
  }

  /**
   * Waters the specified plant and resets its last watered timestamp.
   *
   * @param plant the plant to water
   */
  public void waterPlant(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    managedPlant.moistureSensor.water();
    plant.setMoistureLevel(managedPlant.moistureSensor.getCurrentMoisture());
    managedPlant.lastWatered = LocalDateTime.now();
  }

  /**
   * Retrieves the managed plant wrapper or throws an exception if not registered.
   *
   * @param plant the plant to retrieve
   * @return the corresponding ManagedPlant object
   * @throws IllegalArgumentException if the plant is not registered
   */
  private ManagedPlant getManagedPlantOrThrow(Plant plant) {
    ManagedPlant managedPlant = managedPlants.get(plant);
    if (managedPlant == null) {
      throw new IllegalArgumentException("Plant '" + plant.getName() + "' is not registered.");
    }
    return managedPlant;
  }

  /**
   * Parses the ideal environmental conditions from the plant species.
   *
   * @param species the species of the plant
   * @return a new IdealCondition object
   */
  private IdealCondition parseIdealCondition(PlantSpecies species) {
    try {
      double idealTemp = Double.parseDouble(species.getIdealTemperature());
      double tolerance = 4.0;
      double minTemp = idealTemp - tolerance;
      double maxTemp = idealTemp + tolerance;
      double idealMoisture = species.getCareInstruction().getMinMoisture() + 15;
      return new IdealCondition(maxTemp, minTemp, idealMoisture);
    } catch (Exception e) {
      System.err.println("Could not parse ideal conditions for " + species.getName() + ". Using fallback values.");
      return new IdealCondition(25, 18, 50);
    }
  }
}
