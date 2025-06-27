package de.hhn.it.devtools.apis.plantcare;

/**
 * Contains care instructions for a plant species, such as minimum moisture level
 * and recommended watering interval.
 */
public class PlantCareInstruction {
  private final double minMoisture;
  private final int wateringIntervalDays;

  /**
   * Constructs a new PlantCareInstruction with the given parameters.
   *
   * @param minMoisture          the minimum acceptable moisture level for the plant
   * @param wateringIntervalDays the recommended number of days between waterings
   */
  public PlantCareInstruction(double minMoisture, int wateringIntervalDays) {
    this.minMoisture = minMoisture;
    this.wateringIntervalDays = wateringIntervalDays;
  }

  /**
   * Gets the minimum moisture level required to keep the plant healthy.
   *
   * @return the minimum moisture level (as a percentage)
   */
  public double getMinMoisture() {
    return minMoisture;
  }

  /**
   * Gets the recommended interval between waterings.
   *
   * @return the number of days between waterings
   */
  public int getWateringIntervalDays() {
    return wateringIntervalDays;
  }
}