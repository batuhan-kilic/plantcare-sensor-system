package de.hhn.it.devtools.components.plantcare;

/**
 * Enum representing various environmental scenarios that affect plant moisture levels.
 * <p>
 * Each scenario simulates a specific environmental condition with a corresponding
 * moisture delta value that can be used to adjust plant sensor behavior in the simulation.
 */
public enum Scenario {

  /**
   * A hot and dry scenario simulating desert-like conditions, leading to rapid moisture loss.
   */
  DESERT_OF_DOOM("Desert of Doom", 5.0),

  /**
   * A balanced and easy-going environment with no added moisture impact.
   */
  MILD_AND_MANAGEABLE("Mild & Manageable", 0.0),

  /**
   * An extremely wet and humid scenario simulating a flood-like condition,
   * where the environment adds extra moisture.
   */
  TSUNAMI_TUESDAY("Tsunami Tuesday", -5.0),

  /**
   * A chaotic indoor scenario with moderate moisture increase due to simulated turbulence.
   */
  GREAT_INDOOR_TORNADO("Great Indoor Tornado", -2.0),

  /**
   * A slightly unstable nighttime scenario with mild moisture increase.
   */
  MIDNIGHT_MELODRAMA("Midnight Melodrama", -1.0);

  private final String displayName;
  private final double moistureDelta;

  /**
   * Constructs a new scenario with a display name and moisture delta value.
   *
   * @param displayName   human-readable name for the scenario
   * @param moistureDelta change in moisture caused by this scenario (positive = drying, negative = moistening)
   */
  Scenario(String displayName, double moistureDelta) {
    this.displayName = displayName;
    this.moistureDelta = moistureDelta;
  }

  /**
   * Returns the display name of the scenario.
   *
   * @return the scenario's name as shown in the UI
   */
  public String getDisplayName() {
    return displayName;
  }

  /**
   * Returns the moisture delta associated with the scenario.
   * This value can be used to adjust simulated moisture readings.
   *
   * @return the moisture delta
   */
  public double getMoistureDelta() {
    return moistureDelta;
  }

  /**
   * Returns the display name as the string representation of this scenario.
   *
   * @return display name
   */
  @Override
  public String toString() {
    return displayName;
  }

  public void apply(MoistureSensor sensor) {
  }

  public void apply(TemperatureSensor sensor) {

  }
}