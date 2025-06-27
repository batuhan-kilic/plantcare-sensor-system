package de.hhn.it.devtools.apis.plantcare;

/**
 * Public API for controlling the plant care demo simulation.
 * Allows adjusting simulation time and retrieving sensor values like temperature and moisture.
 * This interface is used by the demo UI. The implementation resides in the components module.
 */
public interface DemoControlFacade {

  /**
   * Fast-forwards the simulation by the given number of hours.
   *
   * @param hours number of hours to skip
   */
  void skipHours(int hours);

  /**
   * Resets the simulation to hour 0 and moisture to 100%.
   */
  void reset();

  void setWeather(Weather weather);

  void water();

  /**
   * Returns the current hour of the simulation.
   *
   * @return current simulated hour (0–23)
   */
  int getCurrentHour();

  /**
   * Returns the current temperature.
   *
   * @return temperature in degrees Celsius
   */
  double getCurrentTemperature();

  /**
   * Returns the current soil moisture level.
   *
   * @return moisture level in percent
   */
  double getCurrentMoisture();

  /**
   * Gets the current weather condition.
   *
   * @return The current Weather enum value.
   */
  Weather getCurrentWeather();
}
