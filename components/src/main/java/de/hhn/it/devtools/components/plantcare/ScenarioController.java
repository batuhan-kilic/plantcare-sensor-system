package de.hhn.it.devtools.components.plantcare;

/**
 * Controls the currently active environmental scenario and adjusts moisture values accordingly.
 *
 * <p>This class manages the selected {@link Scenario} and provides a method to adjust
 * simulated plant moisture levels based on the active scenario's impact.
 */
public class ScenarioController {

  /**
   * The currently active scenario. Defaults to MILD_AND_MANAGEABLE.
   */
  private Scenario activeScenario = Scenario.MILD_AND_MANAGEABLE;

  /**
   * Returns the currently active scenario.
   *
   * @return the active {@link Scenario}
   */
  public Scenario getActiveScenario() {
    return activeScenario;
  }

  /**
   * Sets the active scenario to the provided one.
   *
   * @param scenario the scenario to activate
   */
  public void setScenario(Scenario scenario) {
    this.activeScenario = scenario;
  }

  /**
   * Applies the scenario to the moisture sensor.
   *
   * @param sensor the moisture sensor to apply the scenario to
   */
  public void applyScenario(MoistureSensor sensor) {
    if (activeScenario != null) {
      activeScenario.apply(sensor);
    }
  }

  /**
   * Applies the scenario to the temperature sensor.
   *
   * @param sensor the temperature sensor to apply the scenario to
   */
  public void applyScenario(TemperatureSensor sensor) {
    if (activeScenario != null) {
      activeScenario.apply(sensor);
    }
  }


  /**
   * Adjusts the given moisture value based on the active scenario.
   * Ensures the adjusted value is not less than 0%.
   *
   * @param currentValue the original moisture level
   * @return the adjusted moisture level, reduced by the scenario's delta (minimum 0)
   */
  public double adjustMoisture(double currentValue) {
    return Math.max(0, currentValue - activeScenario.getMoistureDelta());
  }
}