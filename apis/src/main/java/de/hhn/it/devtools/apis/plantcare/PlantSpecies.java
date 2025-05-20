package de.hhn.it.devtools.apis.plantcare;

public class PlantSpecies {
    private final String name;
    private final PlantCareInstruction careInstruction;
    private String idealTemperature;
    private String idealMoisture;
    private String idealLight;


    public PlantSpecies(String name, PlantCareInstruction careInstruction,
                        String idealTemperature, String idealMoisture, String idealLight) {
        this.name = name;
        this.careInstruction = careInstruction;
        this.idealTemperature = idealTemperature;
        this.idealMoisture = idealMoisture;
        this.idealLight = idealLight;
    }


    public String getName() { return name; }
    public PlantCareInstruction getCareInstruction() { return careInstruction; }

    public String getIdealTemperature() {
        return idealTemperature;
    }

    public String getIdealMoisture() {
        return idealMoisture;
    }

    public String getIdealLight() {
        return idealLight;
    }
}