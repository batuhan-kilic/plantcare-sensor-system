// Datei: LightSensor.java
package de.hhn.it.devtools.apis.plantcare;

public class LightSensor implements Sensor {
    private double lastValue = 50.0;

    @Override
    public double generateData() {
        lastValue += Math.random() * 10 - 5; // simuliert leichte Schwankung
        return Math.max(0, Math.min(100, lastValue));
    }
}