package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

import java.util.List;

/**
 * Konsolen-Demo zur Nutzung des PlantCareServiceImpl.
 */
public class DemoPlantCareUsage {

  public static void main(String[] args) {
    // Service erstellen
    PlantCareService service = new PlantCareServiceImpl();

    // Beispielpflanze: Tulpe
    PlantCareInstruction tulpeInstr = new PlantCareInstruction(30, 2);
    PlantSpecies tulpe = new PlantSpecies("Tulpe", tulpeInstr, "18–25°C", "Not too moist");
    Plant tulpe1 = new Plant("Tulpe 1", tulpe, "Fensterbank");

    // Beispielpflanze: Kaktus
    PlantCareInstruction kaktusInstr = new PlantCareInstruction(10, 14);
    PlantSpecies kaktus = new PlantSpecies("Kaktus", kaktusInstr, "20–35°C", "Dry");
    Plant kaktus1 = new Plant("Kaktus 1", kaktus, "Regal");

    // Pflanzen registrieren
    service.registerPlant(tulpe1, new MoistureSensor(), new TemperatureSensor());
    service.registerPlant(kaktus1, new MoistureSensor(), new TemperatureSensor());

    // Eine Simulationsrunde ausführen
    service.simulate();

    // Zustand & Warnungen & Tipps anzeigen
    for (Plant plant : List.of(tulpe1, kaktus1)) {
      System.out.println("\n==== " + plant.getName() + " ====");
      PlantCondition current = service.getCurrentCondition(plant);
      IdealCondition ideal = new IdealCondition(25, 18, 50);

      System.out.println("Aktueller Zustand: " + current);
      System.out.println("Ist gesund? " + (service.isHealthy(current, ideal) ? "Ja" : "Nein"));

      List<String> warnings = service.getWarnings(current, ideal);
      if (!warnings.isEmpty()) {
        System.out.println("Warnungen:");
        warnings.forEach(w -> System.out.println("  - " + w));
      }

      List<String> tips = service.getCareTips(plant);
      if (!tips.isEmpty()) {
        System.out.println("Pflegehinweise:");
        tips.forEach(t -> System.out.println("  - " + t));
      }
    }
  }
}
