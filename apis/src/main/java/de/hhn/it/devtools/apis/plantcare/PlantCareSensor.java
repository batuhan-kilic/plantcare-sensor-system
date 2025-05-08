package de.hhn.it.devtools.apis.plantcare;

/**
 * Konfiguration zu aktivierung oder deaktivierung der Sensoren.
 *
 * @param temperatureSensorEnabled gibt an, ob der Sensor für die Temperaturen aktiviert ist
 * @param moistureSensorEnabled gibt an, ob der Sensor für die Feuchtigkeiten aktiviert ist
 * @param lightSensorEnabled gibt an, ob der Sensor für das Licht aktiviert ist
 */

public record PlantCareSensor(boolean temperatureSensorEnabled, boolean moistureSensorEnabled,
                             boolean lightSensorEnabled) {}
