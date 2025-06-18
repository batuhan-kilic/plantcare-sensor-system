package de.hhn.it.devtools.apis.plantcare;

import java.time.LocalDateTime;

/**
 * Interface for sensors generating time-stamped data.
 */
public interface Sensor {
    /**
     * Generates a new sensor reading.
     *
     * @return a newly generated data value
     */
    double generateData();

    /**
     * Skips the specified number of hours without generating intermediate readings.
     *
     * @param hours the number of hours to skip
     */
    void skipHours(int hours);

    /**
     * Retrieves the timestamp of the last generated data.
     *
     * @return the timestamp of the last data generation
     */
    java.time.LocalDateTime getLastTimestamp();
}