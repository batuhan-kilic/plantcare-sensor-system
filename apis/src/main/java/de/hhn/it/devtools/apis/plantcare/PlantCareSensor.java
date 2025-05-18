package de.hhn.it.devtools.apis.plantcare;

/**
 * Konfiguration zu Aktivierung oder deaktivierung der Sensoren.
 *
 * @param temperatureSensorEnabled gibt an, ob der Sensor für die Temperaturen aktiviert ist
 * @param moistureSensorEnabled gibt an, ob der Sensor für die Feuchtigkeit aktiviert ist
 * @param lightSensorEnabled gibt an, ob der Sensor für das Licht aktiviert ist
 */

public record PlantCareSensor(boolean temperatureSensorEnabled, boolean moistureSensorEnabled, boolean lightSensorEnabled) {
  public boolean anySensorEnabled() {
    return temperatureSensorEnabled || moistureSensorEnabled || lightSensorEnabled;
  }

  @Override
  public String toString() {
    return "Sensoren: Temp=" + temperatureSensorEnabled + ", Moisture=" + moistureSensorEnabled + ", Light=" + lightSensorEnabled;
  }
}
