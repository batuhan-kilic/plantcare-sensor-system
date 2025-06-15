package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

import java.util.List;

/**
 * Demo application for simulating and displaying plant conditions using
 * PlantCareService and DemoControlFacade.
 */
public class DemoPlantCareUsage {

  public static void main(String[] args) {
    // Create plant care service and demo control facade
    PlantCareService plantCareService = new PlantCareServiceImpl();
    DemoControlFacade demoControl = new DemoPlantCareUsageImpl();

    // Create example plants
    PlantCareInstruction tulipCare = new PlantCareInstruction(30, 2);
    PlantSpecies tulip = new PlantSpecies("Tulpe", tulipCare, "18–25°C", "Nicht zu feucht");
    Plant tulip1 = new Plant("Tulpe 1", tulip, "Fensterbank");

    PlantCareInstruction cactusCare = new PlantCareInstruction(10, 14);
    PlantSpecies cactus = new PlantSpecies("Kaktus", cactusCare, "20–35°C", "Trocken");
    Plant cactus1 = new Plant("Kaktus 1", cactus, "Regal");

    // Register plants with new sensors
    MoistureSensor tulipMoisture = new MoistureSensor();
    TemperatureSensor tulipTemp = new TemperatureSensor();
    plantCareService.registerPlant(tulip1, tulipMoisture, tulipTemp);

    MoistureSensor cactusMoisture = new MoistureSensor();
    TemperatureSensor cactusTemp = new TemperatureSensor();
    plantCareService.registerPlant(cactus1, cactusMoisture, cactusTemp);

    // Simulate passage of time (e.g. 6 hours)
    demoControl.skipHours(6);
    plantCareService.simulate();

    // Output sensor data and recommendations
    System.out.println("=== Zeitsprung: " + demoControl.getCurrentHour() + " Uhr ===");
    System.out.println("Temperatur: " + demoControl.getCurrentTemperature() + " °C");
    System.out.println("Feuchtigkeit: " + demoControl.getCurrentMoisture() + " %");

    for (Plant plant : List.of(tulip1, cactus1)) {
      System.out.println("\n==== " + plant.getName() + " ====");
      PlantCondition current = plantCareService.getCurrentCondition(plant);
      IdealCondition ideal = new IdealCondition(25, 18, 50);

      System.out.println("Aktueller Zustand: " + current);
      System.out.println("Ist gesund? " + (plantCareService.isHealthy(current, ideal) ? "Ja" : "Nein"));

      List<String> warnings = plantCareService.getWarnings(current, ideal);
      if (!warnings.isEmpty()) {
        System.out.println("Warnungen:");
        warnings.forEach(w -> System.out.println("  - " + w));
      }

      List<String> tips = plantCareService.getCareTips(plant);
      if (!tips.isEmpty()) {
        System.out.println("Pflegehinweise:");
        tips.forEach(t -> System.out.println("  - " + t));
      }
    }
  }
}
