package de.hhn.it.devtools.apis.plantcare;

public class DemoPlantCareUsage {
  public static void main(String[] args) {
    // Pflanze wird angelegt
    Plant plant = new Plant("Tulpe");
    // Konfiguration des Sensor Aktivieren
    SensorConfig config = new SensorConfig(true,true,true);
    // Idealebedingungen der Pflanze
    IdealCondition idealCondition = new IdealCondition();
  }
}
