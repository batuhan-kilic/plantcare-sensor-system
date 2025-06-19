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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementation of the {@link PlantCareService} interface.
 */
public class PlantCareServiceImpl implements PlantCareService {

  /**
   * Private inner class to bundle the sensors belonging to a plant.
   * Easier to maintain than managing two separate maps for the sensors.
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
   * Constructor that initializes only the managedPlants map.
   */
  public PlantCareServiceImpl() {
    this.managedPlants = new HashMap<>();
  }

  /**
   * Registers a new plant along with its sensors for monitoring.
   *
   * @param plant       the plant to monitor
   * @param moisture    configuration for the moisture sensor
   * @param temperature configuration for the temperature sensor
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Pflanze darf nicht null sein.");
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
   * @return        true if the plant is healthy; false otherwise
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
   * @return        a list of warning messages
   */
  @Override
  public List<String> getWarnings(PlantCondition current, IdealCondition ideal) {
    List<String> warnings = new ArrayList<>();

    if (current.temperature() < ideal.minTemperature()) {
      warnings.add("Temperatur ist zu niedrig.");
    }
    if (current.temperature() > ideal.maxTemperature()) {
      warnings.add("Temperatur ist zu hoch.");
    }

    if (current.moisture() < ideal.idealMoisture() - 10) {
      warnings.add("Bodenfeuchtigkeit ist zu niedrig.");
    }
    if (current.moisture() > ideal.idealMoisture() + 10) {
      warnings.add("Bodenfeuchtigkeit ist zu hoch.");
    }
    return warnings;
  }

  /**
   * Returns a list of care tips for a plant.
   *
   * @return a list of plant care tips
   */
  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    List<String> warnings = getWarnings(current, ideal);
    List<String> tips = new ArrayList<>();

    for (String warning : warnings) {
      if (warning.contains("Bodenfeuchtigkeit ist zu niedrig")) {
        tips.add("Gieße die Pflanze!");
      }
      if (warning.contains("Bodenfeuchtigkeit ist zu hoch")) {
        tips.add("Die Erde ist zu feucht. Staunässe vermeiden und vorerst nicht gießen.");
      }
      if (warning.contains("Temperatur ist zu niedrig")) {
        tips.add("Stelle die Pflanze an einen wärmeren Ort.");
      }
      if (warning.contains("Temperatur ist zu hoch")) {
        tips.add("Stelle die Pflanze an einen kühleren Ort.");
      }
    }

    PlantCareInstruction instructions = plant.getSpecies().getCareInstruction();
    long wateringInterval = instructions.getWateringIntervalDays();
    long daysSinceLastWatering = ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "Es sind %d Tage seit dem letzten Gießen vergangen (Empfehlung: %d Tage). Es könnte Zeit sein, die Feuchtigkeit zu prüfen.",
          daysSinceLastWatering,
          wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("Alles in Ordnung! Keine besonderen Maßnahmen erforderlich.");
    }
    return tips;
  }

  /**
   * Simulates a single time step (one hour).
   */
  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      double newMoisture = managedPlant.moistureSensor.generateData();
      plant.setMoistureLevel(newMoisture);

      double newTemp = managedPlant.temperatureSensor.generateData();
      // plant.setTemperature(newTemp);
    }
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
      throw new IllegalArgumentException("Pflanze '" + plant.getName() + "' ist nicht registriert.");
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
      // Create a tolerance range around this ideal value
      double idealTemp = Double.parseDouble(species.getIdealTemperature());
      double tolerance = 4.0; // +/- 4 Grad Celsius as tolerance
      double minTemp = idealTemp - tolerance;
      double maxTemp = idealTemp + tolerance;

      double idealMoisture = species.getCareInstruction().getMinMoisture() + 15;

      return new IdealCondition(maxTemp, minTemp, idealMoisture);
    } catch (Exception e) {
      System.err.println("Konnte Idealbedingungen für " + species.getName() + " nicht parsen. Verwende Standardwerte.");
      return new IdealCondition(25, 18, 50); // Fallback-Werte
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
}
