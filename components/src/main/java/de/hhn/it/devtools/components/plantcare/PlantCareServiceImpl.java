package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;

public class PlantCareServiceImpl {
    private final Plant plant;
    private final MoistureSensor sensor;

    public PlantCareServiceImpl(Plant plant, MoistureSensor sensor) {
        this.plant = plant;
        this.sensor = sensor;
    }

    public void simulateDay() {
        double newMoisture = sensor.generateData();
        plant.setMoistureLevel(newMoisture);
    }

    public boolean checkIfNeedsWater() {
        return plant.needsWatering();
    }

    public void waterPlant() {
        sensor.water();
        plant.setMoistureLevel(100);
    }

    public Plant getPlant() {
        return plant;
    }
}
