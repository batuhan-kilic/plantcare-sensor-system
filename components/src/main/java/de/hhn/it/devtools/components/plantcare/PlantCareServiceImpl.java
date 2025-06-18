package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Implementation of the {@link PlantCareService} interface, responsible for monitoring
 * and simulating the condition of registered plants based on sensor data.
 */
public class PlantCareServiceImpl implements PlantCareService {

  /**
   * Private inner class used to group all sensor-related data for a plant.
   * This structure improves maintainability over using multiple maps.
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

  /**
   * Constructs a new instance of {@code PlantCareServiceImpl} with an empty plant registry.
   */
  public PlantCareServiceImpl() {
    this.managedPlants = new HashMap<>();
  }

  /**
   * Registers a new plant along with its sensors.
   *
   * @param plant       the plant to monitor
   * @param moisture    the sensor for soil moisture
   * @param temperature the sensor for temperature
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
  }

  /**
   * Retrieves the current simulated sensor data for a given plant.
   *
   * @param plant the plant to inspect
   * @return the current plant condition based on sensor readings
   */
  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);

    double currentMoisture = managedPlant.moistureSensor.getCurrentMoisture();
    double currentTemp = managedPlant.temperatureSensor.getCurrentTemperature();

    return new PlantCondition(currentTemp, currentMoisture);
  }

  /**
   * Checks whether the current condition falls within the ideal range.
   *
   * @param current the current sensor readings
   * @param ideal   the ideal environmental conditions
   * @return true if the plant is considered healthy, false otherwise
   */
  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Returns a list of warning messages based on deviations from ideal conditions.
   *
   * @param current the current condition of the plant
   * @param ideal   the ideal environmental parameters
   * @return a list of warning strings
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
   * Provides a list of care tips based on the plant's current state and care instructions.
   *
   * @param plant the plant for which tips are requested
   * @return a list of care tips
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
        tips.add("Water the plant!");
      }
      if (warning.contains("Temperature is too low")) {
        tips.add("Move the plant to a warmer location.");
      }
      if (warning.contains("Temperature is too high")) {
        tips.add("Move the plant to a cooler location.");
      }
    }

    PlantCareInstruction instructions = plant.getSpecies().getCareInstruction();
    long wateringInterval = instructions.getWateringIntervalDays();
    long daysSinceLastWatering =
        ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "It has been %d days since last watering (recommended: every %d days). Consider checking the moisture level.",
          daysSinceLastWatering,
          wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("Everything is fine! No special care needed.");
    }

    return tips;
  }

  /**
   * Simulates the passing of one hour for all registered plants by updating sensor values.
   */
  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      double newMoisture = managedPlant.moistureSensor.generateData();
      plant.setMoistureLevel(newMoisture);

      managedPlant.temperatureSensor.generateData();
    }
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
   * @return the corresponding {@code ManagedPlant} object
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
   * @return a new {@code IdealCondition} object
   */
  private IdealCondition parseIdealCondition(PlantSpecies species) {
    try {
      String tempRange = String.valueOf(species.getIdealTemperature()).replace("°C", "").trim();
      String[] temps = tempRange.split("–|-");

      double minTemp = Double.parseDouble(temps[0].trim());
      double maxTemp = Double.parseDouble(temps[1].trim());

      double idealMoisture = species.getCareInstruction().getMinMoisture() + 15;

      return new IdealCondition(maxTemp, minTemp, idealMoisture);
    } catch (Exception e) {
      System.err.println(
          "Could not parse ideal conditions for " + species.getName() + ". Using default values.");
      return new IdealCondition(25, 18, 50);
    }
  }
}