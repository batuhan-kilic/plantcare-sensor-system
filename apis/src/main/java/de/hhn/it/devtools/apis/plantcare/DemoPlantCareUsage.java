package de.hhn.it.devtools.apis.plantcare;

/**
 * DemoPlantCareUsage zeigt an wie die PlantCareService Klasse genutzt werden wird/soll.
 *
 * @
 */

public class DemoPlantCareUsage {
  public static void main(String[] args) {
    // Pflanze wird angelegt
    Plant plant = new Plant("Tulpe");

    // Konfiguration des Sensor Aktivieren
    PlantCareSensor config = new PlantCareSensor(true,true,true);

    // PlantCareService Fassade noch nicht Implementiert
    PlantCareService service = null;


    // Pflanze wird registriert/erstellt
    // Aktuelle Bedingungen werden simuliert
    // Zustände werden überprüft
    // Warnings werden abgerufen

  }
}
