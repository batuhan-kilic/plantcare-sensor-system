package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * MoistureSensor simulates a soil moisture sensor that provides a reading every simulated hour.
 * The moisture value ranges from 0% (completely dry) to 100% (fully saturated).
 *
 * <p>Each call to {@code generateData()} advances the simulation by one hour.
 * Moisture decreases over time due to:
 * <ul>
 *   <li>A configurable base evaporation rate (constant per hour)</li>
 *   <li>An additional time-of-day-dependent component (sinusoidal: maximum at noon, minimum at night)</li>
 *   <li>A small amount of random noise to make the values more realistic</li>
 * </ul>
 *
 * <p>The sensor can be configured via the constructor to suit various scenarios by setting the
 * initial moisture level, base evaporation rate, sinusoidal amplitude, and noise level.
 *
 * <p>For typical use cases, a default constructor is also provided with reasonable values.
 */
public class MoistureSensor implements Sensor {

  private final double baseDrop;
  private final double dailyAmplitude;
  private final double maxNoise;
  private final double minValue;
  private final Random random = new Random();

  private double currentMoisture;
  private int currentHour;
  private LocalDateTime lastTimestamp;

  /**
   * Constructs a custom MoistureSensor with specified behavior.
   *
   * @param initial   initial moisture level in percent (0–100)
   * @param baseDrop  base moisture loss per hour in percent
   * @param amplitude additional sinusoidal moisture loss per hour in percent
   * @param noise     maximum random noise added per hour in percent
   */
  public MoistureSensor(double initial, double baseDrop, double amplitude, double noise) {
    this.currentMoisture = initial;
    this.baseDrop = baseDrop;
    this.dailyAmplitude = amplitude;
    this.maxNoise = noise;
    this.minValue = 0.0;
  }

  /**
   * Constructs a MoistureSensor with default settings:
   * <ul>
   *   <li>100% initial moisture</li>
   *   <li>0.5% base evaporation per hour</li>
   *   <li>1.0% sinusoidal component</li>
   *   <li>±0.3% random noise</li>
   * </ul>
   */
  public MoistureSensor() {
    this.currentMoisture = 100;
    this.baseDrop = 0.5;
    this.dailyAmplitude = 1.0;
    this.maxNoise = 0.3;
    this.minValue = 0.0;
  }

  /**
   * Simulates one hour of evaporation and returns the updated moisture value.
   * After 24 calls, a full day is simulated.
   *
   * @return the current soil moisture in percent
   */
  @Override
  public double generateData() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double evap = baseDrop + dailyAmplitude * Math.sin(angle);

    double noise = (random.nextDouble() - 0.5) * 2 * maxNoise;
    double loss = Math.max(0, evap + noise);

    currentMoisture = Math.max(0, currentMoisture - loss);
    lastTimestamp = LocalDateTime.now();

    currentHour = (currentHour + 1) % 24;
    return currentMoisture;
  }

  /**
   * Simulates watering the plant by setting the moisture level to 100%.
   */
  public void water() {
    currentMoisture = 100.0;
  }

  /**
   * Simulates partial watering up to a target moisture level (max. 100%).
   *
   * @param target the target moisture level (will be capped at 100%)
   */
  public void water(double target) {
    currentMoisture = Math.min(100.0, target);
  }

  /**
   * Skips a number of simulated hours without generating data.
   *
   * @param hours the number of hours to skip
   */
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Returns the current moisture level without simulating a new hour.
   *
   * @return the current soil moisture in percent
   */
  public double getCurrentMoisture() {
    lastTimestamp = LocalDateTime.now();
    return currentMoisture;
  }

  /**
   * Returns the timestamp of the last generated or queried reading.
   *
   * @return the timestamp of the last sensor activity
   */
  public LocalDateTime getLastTimestamp() {
    return lastTimestamp;
  }
}