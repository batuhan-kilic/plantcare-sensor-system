package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

import java.util.List;

/**
 * Demo application for simulating and displaying plant conditions using
 * PlantCareService, DemoControlFacade and PlantConditionEvaluator.
 */
public class DemoPlantCareUsage {

  public static void main(String[] args) {
    // Create services
    ScenarioController scenarioController = new ScenarioController();
    PlantCareService plantCareService = new PlantCareServiceImpl(scenarioController);
    DemoControlFacade demoControl = new DemoPlantCareUsageImpl();
    PlantConditionEvaluator evaluator = new PlantConditionEvaluator();

    // Define care instructions
    PlantCareInstruction tulipCare = new PlantCareInstruction(30, 2);
    PlantCareInstruction cactusCare = new PlantCareInstruction(10, 14);

    // Create plant species using doubles for temperature and moisture
    PlantSpecies tulip = new PlantSpecies("Tulpe", tulipCare, 18.0, 25.0, 60.0);
    PlantSpecies cactus = new PlantSpecies("Kaktus", cactusCare, 20.0, 35.0, 40.0);

    // Create plant instances
    Plant tulip1 = new Plant("Tulpe 1", tulip, "Fensterbank");
    Plant cactus1 = new Plant("Kaktus 1", cactus, "Regal");

    // Register plants with sensors
    plantCareService.registerPlant(tulip1, new MoistureSensor(), new TemperatureSensor());
    plantCareService.registerPlant(cactus1, new MoistureSensor(), new TemperatureSensor());

    // Simulate passage of time (e.g. 6 hours)
    demoControl.skipHours(6);
    plantCareService.simulate();

    // Output sensor data and recommendations
    System.out.println("=== Zeitsprung: " + demoControl.getCurrentHour() + " Uhr ===");
    System.out.printf("Temperatur: %.1f °C%n", demoControl.getCurrentTemperature());
    System.out.printf("Feuchtigkeit: %.1f %% %n", demoControl.getCurrentMoisture());

    for (Plant plant : List.of(tulip1, cactus1)) {
      System.out.println("\n==== " + plant.getName() + " ====");
      PlantCondition current = plantCareService.getCurrentCondition(plant);

      // Create ideal condition from species
      PlantSpecies species = plant.getSpecies();
      IdealCondition ideal = new IdealCondition(
          species.getMaxIdealTemperature(),
          species.getMinIdealTemperature(),
          species.getIdealMoisture()
      );

      // Display condition and evaluation
      System.out.println("Aktueller Zustand: " + current);
      System.out.println("Ist gesund? " + (plantCareService.isHealthy(current, ideal) ? "Ja" : "Nein"));

      // Show warnings
      List<String> warnings = plantCareService.getWarnings(current, ideal);
      if (!warnings.isEmpty()) {
        System.out.println("Warnungen:");
        warnings.forEach(w -> System.out.println("  - " + w));
      }

      // Show care tips
      List<String> tips = plantCareService.getCareTips(plant);
      if (!tips.isEmpty()) {
        System.out.println("Pflegehinweise:");
        tips.forEach(t -> System.out.println("  - " + t));
      }

      // Extra: structured moisture level evaluation (GREEN, YELLOW, RED)
      PlantConditionEvaluator.ConditionLevel level = evaluator.evaluateMoistureLevel(plant);
      System.out.println("Zustand der Feuchtigkeit: " + level);
    }
  }
}
