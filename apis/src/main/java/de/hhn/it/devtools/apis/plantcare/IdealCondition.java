package de.hhn.it.devtools.apis.plantcare;

/**
 * Describes the ideal conditions for a plant.
 *
 * @param maxTemperature the maximum ideal temperature
 * @param minTemperature the minimum ideal temperature
 * @param idealMoisture  the ideal moisture level
 */
public record IdealCondition(double maxTemperature, double minTemperature, double idealMoisture) {

  /**
   * Checks whether the current plant condition is within the ideal range.
   *
   * @param current the current sensor data
   * @return true if all values are within the ideal range, false otherwise
   */
  public boolean isWithinIdeal(PlantCondition current) {
    return current.temperature() >= minTemperature
        && current.temperature() <= maxTemperature
        && Math.abs(current.moisture() - idealMoisture) <= 10;
  }

  @Override
  public String toString() {
    return String.format("Ideal: %.1f°C–%.1f°C | %.1f%%", minTemperature, maxTemperature,
        idealMoisture);
  }
}