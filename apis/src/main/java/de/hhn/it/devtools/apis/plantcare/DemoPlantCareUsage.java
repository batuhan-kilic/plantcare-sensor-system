package de.hhn.it.devtools.apis.plantcare;

/**
 * DemoPlantCareUsage zeigt an wie die PlantCareService Klasse genutzt werden wird/soll.
 */
public class DemoPlantCareUsage {
  public static void main(String[] args) {
    // Pflanze wird angelegt
    Plant plant = new Plant("Tulpe");

    // Konfiguration des Sensor Aktivieren
    SensorConfig config = new SensorConfig(true,true,true);

    // Idealebedingungen der Pflanze
<<<<<<< HEAD
    IdealCondition ideal = new IdealCondition(40.0, 25.0, 18.0, 10.0, 15.0);

    // PlantCareService Fassade noch nicht implememntiert
    PlantCareService service = null;

    // Pflanze wird registriert/erstellt

    // Aktuelle Bedingungen werden simuliert

    // Zustände werden überprüft

    // Warnings werden abgerufen

=======
    IdealCondition idealCondition = new IdealCondition();
>>>>>>> 39bba7d03db7df15733334025a4a1ce361582761
  }
}
