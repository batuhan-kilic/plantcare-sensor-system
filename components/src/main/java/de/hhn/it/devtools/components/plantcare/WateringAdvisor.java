package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;

public class WateringAdvisor {
    public boolean shouldWater(Plant plant) {
        double current = plant.getMoistureLevel();
        double threshold = plant.getSpecies().getCareInstruction().getMinMoisture();
        return current < threshold;
    }
}