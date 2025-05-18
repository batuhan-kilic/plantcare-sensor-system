package de.hhn.it.devtools.apis.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

/**
 * DemoPlantCareUsage zeigt an, wie die PlantCareService Klasse genutzt werden wird/soll.
 */

public class DemoPlantCareUsage {
  public static void main(String[] args) {

    // Servie initialisieren
    PlantCareService service = new PlantCareServiceImpl();

    // Pflanze wird angelegt
    Plant plant = new Plant("Tulpe");

    // Konfiguration des Sensor Aktivieren
    PlantCareSensor sensorConfig = new PlantCareSensor(true,true,true);

    // Pflegeprofil auswählen
    CareInstruction profile = PlantProfile.plantProfile();

    //Pflanze im Service registrieren
    service.registerPlant(plant, sensorConfig);

    //Aktuellen Zustand abrufen
    PlantCondition condition = service.getCurrentCondition(plant);
    System.out.println("Aktueller Zustand: " + condition);

    //ideale Bedingungen werden abgeleitet
    IdealCondition ideal = new IdealCondition(profile.getMaxTemperature(), profile.getMinTemperature(), profile.getIdealMoisture(), profile.getIdealLight());

    //Gesundheitszustand wird abgefragt
    boolean healthy = service.isHealthy(condition, ideal);
    System.out.println("Gesundheitszustand: " + healthy);

    //Warnung ausgeben
    System.out.println("Warnungen: " );
    for (String warning : service.getWarnings(condition, ideal)) {
      System.out.println(warning);
    }

    //Pflegehinweise geben
    System.out.println("Tipps: " );
    for (String tip : service.getCareTips(plant, condition, ideal)) {
      System.out.println(tip);
    }
  }
}
