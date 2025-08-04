package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.IdealCondition;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.PlantWarningListener;
import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of the {@link PlantCareService} interface.
 * Manages plants and their associated sensors, and simulates their environment.
 * Now generates additional warnings for critical moisture levels (0% and 100%)
 * and includes humorous English messages for all warnings.
 */
public class PlantCareServiceImpl implements PlantCareService {

  private static final Logger log = LoggerFactory.getLogger(PlantCareServiceImpl.class);

  /**
   * Helper class that bundles sensors for a specific plant.
   */
  private static class ManagedPlant {
    final MoistureSensor moistureSensor;
    final TemperatureSensor temperatureSensor;
    LocalDateTime lastWatered;
    String customInstructions;

    ManagedPlant(Sensor moisture, Sensor temperature) {
      this.moistureSensor = (MoistureSensor) Objects.requireNonNull(moisture);
      this.temperatureSensor = (TemperatureSensor) Objects.requireNonNull(temperature);
      this.lastWatered = LocalDateTime.now();
      this.customInstructions = null;
    }
  }

  private final Map<Plant, ManagedPlant> managedPlants = new HashMap<>();
  private final SensorHistoryManager historyManager = new SensorHistoryManager();
  private final ScenarioController scenarioController;
  private final List<PlantWarningListener> warningListeners = new ArrayList<>();

  public PlantCareServiceImpl(ScenarioController scenarioController) {
    this.scenarioController = Objects.requireNonNull(scenarioController);
  }

  public PlantCareServiceImpl() {
    this(new ScenarioController());
  }

  @Override
  public void registerPlantWarningListener(PlantWarningListener listener) {
    warningListeners.add(Objects.requireNonNull(listener));
  }

  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
    log.debug("Registered plant {}", plant);
  }

  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    double currentMoisture = mp.moistureSensor.getCurrentMoisture();
    double currentTemp = mp.temperatureSensor.getCurrentTemperature();
    return new PlantCondition(currentTemp, currentMoisture);
  }

  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Generates a list of warning messages for a plant based on its moisture level.
   * This version includes specific warnings for 0% (death) and 100% (drowning) moisture,
   * along with humorous English messages for all warnings.
   *
   * @param current the current condition
   * @param ideal   the ideal condition range
   * @return a list of warning strings
   */
  @Override
  public List<String> getWarnings(PlantCondition current, IdealCondition ideal) {
    List<String> warnings = new ArrayList<>();

    // Check for critical moisture levels first with funny messages
    if (current.moisture() <= 0.0) {
      warnings.add("The plant has departed to the great garden in the sky. RIP.");
      return warnings;
    } else if (current.moisture() >= 100.0) {
      warnings.add("Careful, this plant is drowning! It's like a fish out of water... or water in a fish.");
      return warnings;
    }

    // Check for non-critical moisture levels with funny messages
    if (current.moisture() < ideal.idealMoisture() - 10) {
      warnings.add("This plant is a bit thirsty. Maybe it's time for a drink?");
    } else if (current.moisture() > ideal.idealMoisture() + 10) {
      warnings.add("Whoa! This plant is getting a little too soggy. Back away from the watering can!");
    }

    return warnings;
  }

  /**
   * Generates a list of care tips for a plant based on its current condition and last watering time.
   * The care tips now reflect the new English warnings.
   *
   * @param plant the plant to generate tips for
   * @return a list of care tips strings
   */
  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    List<String> warnings = getWarnings(current, ideal);
    List<String> tips = new ArrayList<>();

    for (String warning : warnings) {
      switch (warning) {
        case "This plant is a bit thirsty. Maybe it's time for a drink?":
          tips.add("Give the plant a good watering.");
          break;
        case "Whoa! This plant is getting a little too soggy. Back away from the watering can!":
          tips.add("Let the soil dry out a bit. Step away from the watering can.");
          break;
        case "The plant has departed to the great garden in the sky. RIP.":
          tips.add("It's too late. Maybe a new plant would be a good idea?");
          break;
        case "Careful, this plant is drowning! It's like a fish out of water... or water in a fish.":
          tips.add("Stop watering immediately! Try to let the soil drain and dry out.");
          break;
        default:
          break;
      }
    }

    PlantCareInstruction instructions = plant.getSpecies().getCareInstruction();
    long wateringInterval = instructions.getWateringIntervalDays();
    long daysSinceLastWatering =
        ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "It's been %d days since the last watering "
              + "(recommended: %d days). Consider checking the moisture.",
          daysSinceLastWatering, wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("Everything is fine. No special care required.");
    }

    return tips;
  }

  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      ManagedPlant mp = entry.getValue();
      scenarioController.applyScenario(mp.moistureSensor);
      scenarioController.applyScenario(mp.temperatureSensor);

      double newMoisture = mp.moistureSensor.generateData();
      entry.getKey().setMoistureLevel(newMoisture);
      historyManager.recordMoisture(entry.getKey(), newMoisture);

      mp.temperatureSensor.generateData();

      // Check for warnings and notify listeners
      Plant plant = entry.getKey();
      List<String> warnings = getWarnings(getCurrentCondition(plant), parseIdealCondition(plant.getSpecies()));
      for (PlantWarningListener listener : warningListeners) {
        listener.onWarning(plant, warnings);
      }
    }
  }

  @Override
  public void waterPlant(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    double idealMoisture = plant.getSpecies().getIdealMoisture();
    mp.moistureSensor.water(idealMoisture);
    plant.setMoistureLevel(mp.moistureSensor.getCurrentMoisture());
    mp.lastWatered = LocalDateTime.now();
    log.info("Plant " + plant.getName() + " was watered");
  }

  @Override
  public void waterPlantTo(Plant plant, Integer value){
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    mp.moistureSensor.water(value);
    plant.setMoistureLevel(mp.moistureSensor.getCurrentMoisture());
    mp.lastWatered = LocalDateTime.now();
    log.info("Plant " + plant.getName() + " was watered to " + value);
  }

  @Override
  public void removePlant(Plant plant) {
    managedPlants.remove(plant);
    log.debug("Plant " + plant.getName() + " removed");
  }

  @Override
  public void updateCareInstructions(Plant plant, String instructions) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    mp.customInstructions = instructions;
    plant.setCustomInstructions(mp.customInstructions);
  }

  @Override
  public Set<Plant> getAllPlants() {
    return Collections.unmodifiableSet(managedPlants.keySet());
  }

  /**
   * Alias for getAllPlants() to support legacy UI code.
   *
   * @return a set of all plants
   */
  @Override
  public Set<Plant> getPlants() {
    return PlantCareService.super.getPlants();
  }

  @Override
  public void update() {
    simulate();
  }

  /**
   * Lookup a managed plant or throw if missing.
   */
  private ManagedPlant getManagedPlantOrThrow(Plant plant) {
    ManagedPlant mp = managedPlants.get(plant);
    if (mp == null) {
      throw new IllegalArgumentException("Plant not registered: " + plant.getName());
    }
    return mp;
  }

  /**
   * Parse ideal condition from species.
   */
  private IdealCondition parseIdealCondition(PlantSpecies sp) {
    return new IdealCondition(
        sp.getMinIdealTemperature(),
        sp.getMaxIdealTemperature(),
        sp.getIdealMoisture()
    );
  }

  @Override
  public String getCustomCareInstructions(Plant plant) {
    return plant.getCustomInstructions();
  }
}
