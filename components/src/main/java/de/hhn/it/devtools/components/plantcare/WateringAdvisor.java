package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;

/**
 * Advises whether a plant needs watering based on its current moisture level
 * and the minimum moisture threshold defined in its care instructions.
 */
public class WateringAdvisor {

  /**
   * Determines if the given plant should be watered.
   *
   * @param plant the plant to check
   * @return {@code true} if the plant's current moisture level is below the
   *        minimum moisture threshold; {@code false} otherwise
   */
  public boolean shouldWater(Plant plant) {
    double current = plant.getMoistureLevel();
    double threshold = plant.getSpecies().getCareInstruction().getMinMoisture();
    return current < threshold;
  }
}