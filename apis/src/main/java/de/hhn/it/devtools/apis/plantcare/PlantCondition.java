package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents the current condition of a plant based on simulated sensor data.
 *
 * @param temperature the current temperature in degrees Celsius
 * @param moisture    the current moisture level as a percentage
 */
public record PlantCondition(double temperature, double moisture) {

  /**
   * Returns a string representation of the plant condition.
   *
   * @return a formatted string showing temperature and moisture level
   */
  @Override
  public String toString() {
    return String.format("%.1fC | %.1f%%", temperature, moisture);
  }
}