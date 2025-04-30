package de.hhn.it.devtools.apis.plantcare;

public record IdealCondition(
    double maxTemperature, double minTemperature, double idealMoisture, double idealLight) {}
