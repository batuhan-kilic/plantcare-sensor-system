package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;

public class MoistureSensor implements Sensor {
    private double lastValue = 100.0;

    @Override
    public double generateData() {
        lastValue -= Math.random() * 2;
        return Math.max(0, lastValue);
    }

    public void water() {
        lastValue = 100.0;
    }
}