package de.hhn.it.devtools.apis.plantcare;

public class Plant {
    private final String name;
    private final PlantSpecies species;
    private double moistureLevel;

    public Plant(String name, PlantSpecies species) {
        this.name = name;
        this.species = species;
        this.moistureLevel = 100.0;
    }

    public String getName() { return name; }
    public PlantSpecies getSpecies() { return species; }
    public double getMoistureLevel() { return moistureLevel; }

    public void setMoistureLevel(double level) {
        this.moistureLevel = Math.max(0, Math.min(100, level));
    }

    public boolean needsWatering() {
        return moistureLevel < species.getCareInstruction().getMinMoisture();
    }
}
