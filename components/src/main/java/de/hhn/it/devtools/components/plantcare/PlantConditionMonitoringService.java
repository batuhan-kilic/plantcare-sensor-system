package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

import java.util.*;

public class PlantConditionMonitoringService {

  private final List<PlantConditionListener> listeners = new ArrayList<>();
  private final PlantCareService plantCareService;

  public PlantConditionMonitoringService(PlantCareService plantCareService) {
    this.plantCareService = plantCareService;
  }

  public void addListener(PlantConditionListener listener) {
    listeners.add(listener);
  }

  public void removeListener(PlantConditionListener listener) {
    listeners.remove(listener);
  }

  public void checkPlantConditions(List<Plant> plants) {
    for (Plant plant : plants) {
      PlantCondition current = plantCareService.getCurrentCondition(plant);
      PlantSpecies species = plant.getSpecies();
      IdealCondition ideal = new IdealCondition(
          species.getMaxIdealTemperature(),
          species.getMinIdealTemperature(),
          species.getIdealMoisture()
      );

      String message = getScenarioMessage(current, ideal);
      if (message != null) {
        for (PlantConditionListener listener : listeners) {
          listener.onConditionAlert(plant, message);
        }
      }
    }
  }

  private String getScenarioMessage(PlantCondition c, IdealCondition ideal) {
    double temp = c.temperature();
    double moisture = c.moisture();

    double minTemperature = ideal.minTemperature();
    double maxTemperature = ideal.maxTemperature();
    double idealMoisture = ideal.idealMoisture();

    if (moisture <= 1.0 && idealMoisture != 0.0) {
      return "CRITICAL! Your plant is about to be dryer than a desert!";
    }

    if (moisture >= 99.0 && idealMoisture != 100.0) {
      return "CRITICAL! Did you plant your plant in the ocean?";
    }

    if (temp <= -60.0 && minTemperature <= -60.0) {
      return "CRITICAL! Your plant is about to experience the ice age!";
    }

    if (temp >= maxTemperature && moisture <= (idealMoisture - 15.0)) {
      return "Cactus Mode Activated – Water your plant before it revolts!";
    }

    if (moisture >= (idealMoisture + 15.0)) {
      return "You’re drowning me! Not all plants are water lilies!";
    }

    return null;
  }
}