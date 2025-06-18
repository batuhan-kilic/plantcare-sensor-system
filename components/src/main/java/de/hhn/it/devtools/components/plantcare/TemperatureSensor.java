package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * Simulates a real-world temperature sensor that produces hourly readings.
 * Each call to {@link #generateData()} represents one hour in the simulation.
 *
 * <p>
 * The temperature across 24 hours follows a sinusoidal curve, where:
 * <ul>
 *   <li>The maximum temperature typically occurs around 4 PM.</li>
 *   <li>The minimum temperature typically occurs just before 4 AM.</li>
 *   <li>To simulate natural variance, random noise is added to each reading.</li>
 * </ul>
 * <p>
 * The constructor allows customization of the average temperature, amplitude, and noise,
 * making it adaptable to different environments. A default constructor provides
 * a typical indoor configuration.
 */
public class TemperatureSensor implements Sensor {

  private double averageTemperature;
  private final double amplitude;
  private final double maxNoise;

  private int currentHour;
  private LocalDateTime lastTimestamp;
  private final Random rand = new Random();

  /**
   * Creates a temperature sensor with a default average of 22°C,
   * ±6°C amplitude, and ±0.5°C random noise.
   */
  public TemperatureSensor() {
    this(22.0, 6.0, 0.5);
  }

  /**
   * Fully parameterized constructor for flexible simulation.
   *
   * @param averageTemperature the average daily temperature (°C)
   * @param amplitude          the amplitude between the average and peak/min temperatures (°C)
   * @param maxNoise           maximum random deviation added to each value (± °C)
   */
  public TemperatureSensor(double averageTemperature, double amplitude, double maxNoise) {
    this.averageTemperature = averageTemperature;
    this.amplitude = amplitude;
    this.maxNoise = maxNoise;
  }

  /**
   * Generates the next hourly temperature reading.
   * After 24 calls, a full day has passed in the simulation.
   *
   * @return the temperature in degrees Celsius (°C)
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
   * Skips a number of hours in the simulation without generating intermediate values.
   * Useful for fast-forwarding in tests or simulations.
   *
   * @param hours number of hours to skip (can be negative)
   */
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Returns the current simulated temperature without advancing the simulation time.
   *
   * @return the current temperature in degrees Celsius (°C)
   */
  public double getCurrentTemperature() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double base = averageTemperature + amplitude * Math.sin(angle);
    double noise = (rand.nextDouble() - 0.5) * 2 * maxNoise;

    lastTimestamp = LocalDateTime.now();
    return base + noise;
  }

  /**
   * Returns the timestamp of the last generated or retrieved temperature reading.
   *
   * @return the last timestamp of a reading
   */
  public LocalDateTime getLastTimestamp() {
    return lastTimestamp;
  }
}