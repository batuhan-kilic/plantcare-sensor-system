package de.hhn.it.devtools.apis.plantcare;

public interface PlantConditionListener {
  void onConditionAlert(Plant plant, String message);
}