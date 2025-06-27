package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;

/**
 * Utility class for evaluating the condition of a plant based on its moisture level.
 */
public class PlantConditionEvaluator {

  /**
   * Enum representing different levels of plant condition.
   */
  public enum ConditionLevel {
    /**
     * Ideal condition — everything is fine.
     */
    GREEN,
    /**
     * Slightly problematic condition — attention may be needed.
     */
    YELLOW,
    /**
     * Critical condition — immediate action required.
     */
    RED
  }

  /**
   * Evaluates the moisture level of the given plant and returns a corresponding condition level.
   *
   * <p>
   * The thresholds are as follows:
   * <ul>
   *   <li>RED: moisture is more than 10 units below the minimum required</li>
   *   <li>YELLOW: moisture is below the minimum but not critical</li>
   *   <li>GREEN: moisture is within acceptable or ideal range</li>
   * </ul>
   * </p>
   *
   * @param plant the plant whose moisture level is being evaluated
   * @return the evaluated {@link ConditionLevel}
   */
  public ConditionLevel evaluateMoistureLevel(Plant plant) {
    double value = plant.getMoistureLevel();
    double min = plant.getSpecies().getCareInstruction().getMinMoisture();

    if (value <= min - 10) {
      return ConditionLevel.RED;
    } else if (value < min) {
      return ConditionLevel.YELLOW;
    } else {
      return ConditionLevel.GREEN;
    }
  }
}