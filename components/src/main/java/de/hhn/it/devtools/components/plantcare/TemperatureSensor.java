package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * TemperatureSensor simulates a real temperature sensor that provides an hourly measurement.
 * Each invocation of generateData() represents one hour in the simulation.
 *
 * <ul>
 *   The temperature profile over 24 hours follows a sinusoidal curve:
 *   the daily maximum typically occurs around 4 PM, the minimum just before 4 AM.
 *   To make the readings more natural, a small random noise component is added.
 *   Through the constructor, the mean value, amplitude, and noise level can be
 *   easily adjusted for different scenarios.
 * </ul>
 * <p>
 * For our use case: default constructor for an indoor environment.
 */
public class TemperatureSensor implements Sensor {
  private double averageTemperature;
  private final double amplitude;
  private final double maxNoise;

  private int currentHour;
  private LocalDateTime lastTimestamp;
  private final Random rand = new Random();

  /**
   * Creates a TemperatureSensor with default settings:
   * 22 °C average, ±6 °C daily amplitude, ±0.5 °C random noise.
   */
  public TemperatureSensor() {
    this(22.0, 6.0, 0.5);
  }

  /**
   * Creates a TemperatureSensor with custom parameters.
   *
   * @param averageTemperature daily average temperature in °C
   * @param amplitude          deviation from average to daily max/min in °C
   * @param maxNoise           maximum random deviation in °C
   */
  public TemperatureSensor(double averageTemperature, double amplitude, double maxNoise) {
    this.averageTemperature = averageTemperature;
    this.amplitude = amplitude;
    this.maxNoise = maxNoise;
  }

  /**
   * Generates the next hourly temperature reading. The value is computed
   * along a sinusoidal daily cycle plus a random noise offset.
   * Updates the timestamp to the current time.
   *
   * @return the generated temperature in °C
   */
  @Override
  public double generateData() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double base = averageTemperature + amplitude * Math.sin(angle);
    double noise = (rand.nextDouble() - 0.5) * 2 * maxNoise;

    lastTimestamp = LocalDateTime.now();
    currentHour = (currentHour + 1) % 24;

    return base + noise;
  }

  /**
   * Skips a specified number of hours without generating intermediate values –
   * useful for testing.
   *
   * @param hours the number of hours to skip (can be negative)
   */
  @Override
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Returns the current temperature without advancing the simulation.
   *
   * @return the current temperature in °C
   */
  public double getCurrentTemperature() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double base = averageTemperature + amplitude * Math.sin(angle);
    double noise = (rand.nextDouble() - 0.5) * 2 * maxNoise;

    lastTimestamp = LocalDateTime.now();
    return base + noise;
  }

  /**
   * Returns the timestamp of the last generated or fetched reading.
   *
   * @return the timestamp of the last reading
   */
  @Override
  public LocalDateTime getLastTimestamp(){
    return lastTimestamp;
  }

  /**
   * Resets the temperature sensor to the start of the daily cycle (ideal starting state).
   */
  public void resetToIdeal() {
    currentHour = 0;
    lastTimestamp = LocalDateTime.now();
  }
}
