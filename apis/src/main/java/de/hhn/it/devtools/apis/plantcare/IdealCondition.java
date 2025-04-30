package de.hhn.it.devtools.apis.plantcare;

public record IdealCondition(
    double maxTemperature, double minTemperature,
    double maxMoisture, double minMoisture,
    double minLight) {
}
