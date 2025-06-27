package de.hhn.it.devtools.components.plantcare;

import java.time.LocalDateTime;

/**
 * Represents a single sensor reading, including the measured value and the timestamp
 * of when the measurement was taken.
 */
public class SensorData {

  /**
   * The value recorded by the sensor (e.g., temperature or moisture).
   */
  private final double value;

  /**
   * The timestamp indicating when the sensor value was recorded.
   */
  private final LocalDateTime timestamp;

  /**
   * Constructs a new SensorData instance with the specified sensor value.
   * The timestamp is set to the current system time.
   *
   * @param value the measured sensor value
   */
  public SensorData(double value) {
    this.value = value;
    this.timestamp = LocalDateTime.now();
  }

  /**
   * Returns the sensor value.
   *
   * @return the recorded value
   */
  public double getValue() {
    return value;
  }

  /**
   * Returns the timestamp of the sensor reading.
   *
   * @return the time when the value was recorded
   */
  public LocalDateTime getTimestamp() {
    return timestamp;
  }
}