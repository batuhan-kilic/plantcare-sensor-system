// Datei: WateringAdvisor.java
package de.hhn.it.devtools.apis.plantcare;

public class WateringAdvisor {
    public boolean shouldWater(Plant plant) {
        double current = plant.getMoistureLevel();
        double threshold = plant.getSpecies().getCareInstruction().getMinMoisture();
        return current < threshold;
    }
}