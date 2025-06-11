package de.hhn.it.devtools.apis.plantcare;

/**
 * Repräsentiert den aktuellen Zustand der Pflanzer, basierend auf simulierten Sensordaten.
 *
 * @param temperature die aktuelle Temperatur in Grad Celsius
 * @param moisture der aktuelle Feuchtigkeitswert in Prozent
 */

public record PlantCondition(double temperature, double moisture) {
  @Override
  public String toString() {
    return String.format("%.1fC | %.1f%%", temperature, moisture);
  }
}