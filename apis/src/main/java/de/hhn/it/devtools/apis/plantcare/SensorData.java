// Datei: SensorData.java
package de.hhn.it.devtools.apis.plantcare;

import java.time.LocalDateTime;

public class SensorData {
    private final double value;
    private final LocalDateTime timestamp;

    public SensorData(double value) {
        this.value = value;
        this.timestamp = LocalDateTime.now();
    }

    public double getValue() { return value; }
    public LocalDateTime getTimestamp() { return timestamp; }
}