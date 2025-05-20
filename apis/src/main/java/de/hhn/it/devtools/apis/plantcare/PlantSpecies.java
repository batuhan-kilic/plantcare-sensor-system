package de.hhn.it.devtools.apis.plantcare;

public class PlantSpecies {
    private final String name;
    private final PlantCareInstruction careInstruction;

    public PlantSpecies(String name, PlantCareInstruction careInstruction) {
        this.name = name;
        this.careInstruction = careInstruction;
    }

    public String getName() { return name; }
    public PlantCareInstruction getCareInstruction() { return careInstruction; }
}