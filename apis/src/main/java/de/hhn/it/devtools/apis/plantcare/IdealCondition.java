package de.hhn.it.devtools.apis.plantcare;

/**
 * Beschreibt die idealen Bedingungen für eine Pflanze
 *
 * @param maxTemperature maximale ideale temperatur.
 * @param minTemperature minimale ideale temperatur.
 * @param idealMoisture ideale Feuchtigkeit.
 * @param idealLight ideale Helligkeit.
 */

public record IdealCondition(double maxTemperature, double minTemperature, double idealMoisture, double idealLight){


  /**
   * Prüft, ob die aktuellen Zustände innerhalb der idealen Werte liegen.
   *
   * @param current aktuelle Sensordaten
   * @return true, wenn alle Werte innerhalb der idealen Werte liegen, sonst false
   */

  public boolean isWithinIdeal(PlantCondition current) {
    return current.Temperature() >= minTemperature && current.Temperature() <= maxTemperature
        && Math.abs(current.moisture() - idealMoisture) <= 10
        && Math.abs(current.light() - idealLight) <= 15;
  }
  @Override
  public String toString() {
    return String.format("Ideal: %.1f-%.1f°C | %.1f%% | %.1f%%", minTemperature, maxTemperature, idealMoisture, idealLight);
  }
}
