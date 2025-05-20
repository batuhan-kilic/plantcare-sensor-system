// Datei: PlantCareInstruction.java
package de.hhn.it.devtools.apis.plantcare;

public class PlantCareInstruction {
    private final double minMoisture;
    private final int wateringIntervalDays;

    public PlantCareInstruction(double minMoisture, int wateringIntervalDays) {
        this.minMoisture = minMoisture;
        this.wateringIntervalDays = wateringIntervalDays;
    }

    public double getMinMoisture() { return minMoisture; }
    public int getWateringIntervalDays() { return wateringIntervalDays; }
}