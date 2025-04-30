package de.hhn.it.devtools.apis.plantcare;

import java.util.List;

public interface PlantCareService {
  void registerPlant(Plant plant, PlantCareSensor config);
  PlantCondition getCurrentCondition(Plant plant);
  boolean isHealthy(PlantCondition current, IdealCondition ideal);
  List<String> getWarnings(PlantCondition current, IdealCondition ideal);
  List<String> getCareTips(Plant plant,PlantCondition current, IdealCondition ideal);
}
