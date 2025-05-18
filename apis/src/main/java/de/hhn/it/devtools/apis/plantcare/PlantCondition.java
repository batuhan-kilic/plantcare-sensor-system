package de.hhn.it.devtools.apis.plantcare;

/**
 * Repräsentiert den aktuellen Zustand der Pflanzer, basierend auf simulierten Sensordaten.
 *
 * @param Temperature die aktuelle Temperatur in Grad Celsius
 * @param moisture der aktuelle Feuchtigkeitswert in Prozent
 * @param light der aktuelle Lichtwert in Prozent
 */

public record PlantCondition(double Temperature, double moisture, double light) {
  @Override
  public String toString() {
    return String.format("%.1fC | %.1f%% | %.1f%%", Temperature, moisture, light);
  }
}
