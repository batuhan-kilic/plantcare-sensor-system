package de.hhn.it.devtools.apis.plantcare;

public class PlantSpecies {
  private final String name;
  private final PlantCareInstruction careInstruction;
  private final String idealTemperature;
  private final String idealMoisture;

  public PlantSpecies(String name,
                      PlantCareInstruction careInstruction,
                      String idealTemperature,
                      String idealMoisture) {
    this.name             = name;
    this.careInstruction  = careInstruction;
    this.idealTemperature = idealTemperature;
    this.idealMoisture    = idealMoisture;
  }

  public String getName() {
    return name;
  }

  public PlantCareInstruction getCareInstruction() {
    return careInstruction;
  }

  public String getIdealTemperature() {
    return idealTemperature;
  }

  public String getIdealMoisture() {
    return idealMoisture;
  }
}
