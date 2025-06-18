package de.hhn.it.devtools.apis.plantcare;

public class PlantSpecies {;
    private final String name;
    private final PlantCareInstruction careInstruction;
    private final double idealTemperature;
    private final double idealMoisture;


    public PlantSpecies(String name, PlantCareInstruction careInstruction,
                        double idealTemperature, double idealMoisture) {
        this.name = name;
        this.careInstruction = careInstruction;
        this.idealTemperature = idealTemperature;
        this.idealMoisture = idealMoisture;
    }


    public String getName() { return name; }
    public PlantCareInstruction getCareInstruction() { return careInstruction; }

    public double getIdealTemperature() {
        return idealTemperature;
    }

    public double getIdealMoisture() {
        return idealMoisture;
    }

}