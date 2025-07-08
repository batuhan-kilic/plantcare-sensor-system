package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Implementation of the {@link PlantCareService} interface.
 * Manages plants and their associated sensors, and simulates their environment.
 */
public class PlantCareServiceImpl implements PlantCareService {

  /**
   * Helper class that bundles sensors for a specific plant.
   */
  private static class ManagedPlant {
    final MoistureSensor moistureSensor;
    final TemperatureSensor temperatureSensor;
    LocalDateTime lastWatered;

    ManagedPlant(Sensor moisture, Sensor temperature) {
      this.moistureSensor = (MoistureSensor) Objects.requireNonNull(moisture);
      this.temperatureSensor = (TemperatureSensor) Objects.requireNonNull(temperature);
      this.lastWatered = LocalDateTime.now();
    }
  }

  private final Map<Plant, ManagedPlant> managedPlants;
  private final SensorHistoryManager historyManager;
  private final ScenarioController scenarioController;

  /**
   * Constructs a PlantCareServiceImpl with scenario controller support.
   *
   * @param scenarioController controller used to apply dynamic simulation scenarios
   */
  public PlantCareServiceImpl(ScenarioController scenarioController) {
    this.managedPlants = new HashMap<>();
    this.historyManager = new SensorHistoryManager();
    this.scenarioController = Objects.requireNonNull(scenarioController);
  }

  /**
   * Default constructor for module service loading.
   * Initializes with a new default ScenarioController.
   */
  public PlantCareServiceImpl() {
    this(new ScenarioController());
  }

  /**
   * Registers a plant and its associated sensors.
   *
   * @param plant       the plant to register
   * @param moisture    the moisture sensor
   * @param temperature the temperature sensor
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
  }

  /**
   * Returns the current sensor data for the specified plant.
   *
   * @param plant the plant to inspect
   * @return the current plant condition
   */
  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);

    double currentMoisture = managedPlant.moistureSensor.getCurrentMoisture();
    double currentTemp = managedPlant.temperatureSensor.getCurrentTemperature();

    return new PlantCondition(currentTemp, currentMoisture);
  }

  /**
   * Determines if the current condition is within the ideal range.
   *
   * @param current the current sensor readings
   * @param ideal   the ideal condition
   * @return true if within range, false otherwise
   */
  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Returns a list of warnings based on current vs. ideal conditions.
   *
   * @param current the current condition
   * @param ideal   the ideal condition
   * @return list of warnings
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
   * Provides care tips based on the plant's condition.
   *
   * @param plant the plant to check
   * @return list of care suggestions
   */
  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    List<String> warnings = getWarnings(current, ideal);
    List<String> tips = new ArrayList<>();

    for (String warning : warnings) {
      if (warning.contains("moisture is too low")) {
        tips.add("Water the plant.");
      }
      if (warning.contains("moisture is too high")) {
        tips.add("Soil is too moist. Avoid overwatering.");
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
    long daysSinceLastWatering = ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "It's been %d days since the last watering (recommended: %d days). Consider checking the moisture.",
          daysSinceLastWatering, wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("Everything is fine. No special care required.");
    }

    return tips;
  }

  /**
   * Simulates a time step and generates new sensor data, optionally modified by a scenario.
   */
  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      // Apply scenario effects if active
      scenarioController.applyScenario((MoistureSensor) managedPlant.moistureSensor);
      scenarioController.applyScenario((TemperatureSensor) managedPlant.temperatureSensor);


      double newMoisture = managedPlant.moistureSensor.generateData();
      plant.setMoistureLevel(newMoisture);
      historyManager.recordMoisture(plant, newMoisture);

      double newTemp = managedPlant.temperatureSensor.generateData();
      // Optional: store temperature if needed
    }
  }

  /**
   * Waters the plant and updates its internal state.
   *
   * @param plant the plant to water
   */
  public void waterPlant(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    double idealMoisture = plant.getSpecies().getIdealMoisture();
    managedPlant.moistureSensor.water(idealMoisture);
    plant.setMoistureLevel(managedPlant.moistureSensor.getCurrentMoisture());
    managedPlant.lastWatered = LocalDateTime.now();
    System.out.println("Ideal soil moisture for " + plant.getName() + ": " + idealMoisture);
  }

  /**
   * Retrieves the moisture history for the given plant.
   *
   * @param plant the plant to look up
   * @return list of historical moisture readings
   */
  public List<SensorData> getMoistureHistory(Plant plant) {
    return historyManager.getMoistureHistory(plant);
  }

  /**
   * Looks up a managed plant or throws an exception if not registered.
   *
   * @param plant the plant to retrieve
   * @return the ManagedPlant instance
   */
  private ManagedPlant getManagedPlantOrThrow(Plant plant) {
    ManagedPlant managedPlant = managedPlants.get(plant);
    if (managedPlant == null) {
      throw new IllegalArgumentException("Plant '" + plant.getName() + "' is not registered.");
    }
    return managedPlant;
  }

  public Set<Plant> getPlants() {
    return managedPlants.keySet();
  }

  /**
   * Parses the ideal condition based on the species of the plant.
   *
   * @param species the species to evaluate
   * @return the ideal condition
   */
  private IdealCondition parseIdealCondition(PlantSpecies species) {
    return new IdealCondition(
        species.getMaxIdealTemperature(),
        species.getMinIdealTemperature(),
        species.getIdealMoisture()
    );
  }
  @Override
  public Set<Plant> getAllPlants() {
    return getPlants();
  }

  @Override
  public void update(){
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      scenarioController.applyScenario((MoistureSensor) managedPlant.moistureSensor);
      scenarioController.applyScenario((TemperatureSensor) managedPlant.temperatureSensor);


      double newMoisture = managedPlant.moistureSensor.getCurrentMoisture();
      plant.setMoistureLevel(newMoisture);
      historyManager.recordMoisture(plant, newMoisture);

      double newTemp = managedPlant.temperatureSensor.getCurrentTemperature();
    }
  }
}
