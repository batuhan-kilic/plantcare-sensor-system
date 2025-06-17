package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementierung des PlantCareService-Interfaces.
 */
public class PlantCareServiceImpl implements PlantCareService {

  /**
   * Private innere Klasse, um die zu einer Pflanze gehörenden Sensoren zu bündeln.
   * Leichter wartbar als zwei Maps für die Sensoren zu verwalten.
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

  /**
   * Konstruktor, in welchem nur die managedPlants-Map erstellt wird.
   */
  public PlantCareServiceImpl() {
    this.managedPlants = new HashMap<>();
  }

  /**
   * Registriert eine Pflanze.
   *
   * @param plant       die zu überwachende Pflanze
   * @param moisture    die Konfiguration des Feuchtigkeitssensors
   * @param temperature die Konfiguration des Temperatursensors
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Pflanze darf nicht null sein.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
  }

  /**
   * Liefert die simulierten Sensordaten für eine Pflanze.
   *
   * @return der aktuelle Zustand der Pflanze
   */
  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);

    double currentMoisture = managedPlant.moistureSensor.getCurrentMoisture();
    double currentTemp = managedPlant.temperatureSensor.getCurrentTemperature();

    return new PlantCondition(currentTemp, currentMoisture);
  }

  /**
   * Prüft, ob sich der Zustand innerhalb der idealen Werte befindet.
   *
   * @param current aktuelle Sensordaten
   * @param ideal   ideale Umweltbedingungen
   * @return true, wenn die Pflanze gesund ist; sonst false
   */
  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Gibt eine Liste von Warnmeldungen zurück, wenn Werte außerhalb der Idealbereiche liegen.
   *
   * @param current aktuelle Sensordaten
   * @param ideal   ideale Umweltbedingungen
   * @return Liste von Warnmeldungen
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
   * Liefert eine Liste von Pflegehinweisen.
   *
   * @return Liste von Tipps zur Pflanzenpflege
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

    // Weitere Tipps wie custom care instructions können hier hinzugefügt werden.

    if (tips.isEmpty()) {
      tips.add("Alles in Ordnung! Keine besonderen Maßnahmen erforderlich.");
    }
    return tips;
  }

  /**
   * Simuliert einen Schritt z.B. eine Stunde
   */
  @Override
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant managedPlant = entry.getValue();

      // MoistureSensor
      double newMoisture = managedPlant.moistureSensor.generateData();
      plant.setMoistureLevel(newMoisture);

      // TemperatureSensor
      managedPlant.temperatureSensor.generateData();
    }
  }

  private ManagedPlant getManagedPlantOrThrow(Plant plant) {
    ManagedPlant managedPlant = managedPlants.get(plant);
    if (managedPlant == null) {
      throw new IllegalArgumentException("Pflanze '" + plant.getName() + "' ist nicht registriert.");
    }
    return managedPlant;
  }

  private IdealCondition parseIdealCondition(PlantSpecies species) {
    try {
      String tempRange = String.valueOf(species.getIdealTemperature()).replace("°C", "").trim();
      String[] temps = tempRange.split("–|-");

      double minTemp = Double.parseDouble(temps[0].trim());
      double maxTemp = Double.parseDouble(temps[1].trim());

      double idealMoisture = species.getCareInstruction().getMinMoisture() + 15;

      return new IdealCondition(maxTemp, minTemp, idealMoisture);
    } catch (Exception e) {
      System.err.println("Konnte Idealbedingungen für " + species.getName() + " nicht parsen. Verwende Standardwerte.");
      return new IdealCondition(25, 18, 50);
    }
  }

  public void waterPlant(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    managedPlant.moistureSensor.water();
    plant.setMoistureLevel(managedPlant.moistureSensor.getCurrentMoisture());

    // Zeitstempel letztes gießen aktualisieren
    managedPlant.lastWatered = LocalDateTime.now();
  }
}
