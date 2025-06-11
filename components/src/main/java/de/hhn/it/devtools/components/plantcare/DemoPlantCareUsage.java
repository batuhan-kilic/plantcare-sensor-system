package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

public class DemoPlantCareUsage {

  public static void main(String[] args) {
    System.out.println("🌿 PlantCare DEMO (Konsolenbasiert)");

    // Pflegeanleitungen definieren
    PlantCareInstruction tulpeInstr = new PlantCareInstruction(30, 2);
    PlantCareInstruction kaktusInstr = new PlantCareInstruction(10, 14);

    // Pflanzenarten anlegen
    PlantSpecies tulpe = new PlantSpecies("Tulpe", tulpeInstr, "18–25°C", "Feucht");
    PlantSpecies kaktus = new PlantSpecies("Kaktus", kaktusInstr, "20–35°C", "Trocken");

    // Pflanzen erstellen
    Plant tulpe1 = new Plant("Tulpe 1", tulpe, "Fensterbank");
    Plant kaktus1 = new Plant("Kaktus 1", kaktus, "Regal");

    // Pflanzen beim Manager registrieren
    PlantManagerSingleton manager = PlantManagerSingleton.getInstance();
    manager.addPlant(tulpe1);
    manager.addPlant(kaktus1);

    // Simuliere einen Tag für alle Pflanzen
    manager.simulateAll();

    // Ausgabe der Ergebnisse
    System.out.println("\n📋 Aktueller Feuchtigkeitsstatus:");
    for (Plant p : manager.getAllPlants()) {
      System.out.printf("- %s (%s): %.2f%% Feuchtigkeit. %s%n",
          p.getName(),
          p.getSpecies().getName(),
          p.getMoistureLevel(),
          p.needsWatering() ? "💧 Muss gegossen werden!" : "✅ Alles in Ordnung");
    }
  }
}
