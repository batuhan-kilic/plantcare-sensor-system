package de.hhn.it.devtools.apis.plantcare;

public record PlantCareSensor(boolean temperatureSensorEnabled, boolean moistureSensorEnabled,
                             boolean lightSensorEnabled) {}
