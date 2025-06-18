package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents a plant species with its name, care instructions,
 * and ideal environmental conditions.
 */
public class PlantSpecies {
  private final String name;
  private final PlantCareInstruction careInstruction;
  private String idealTemperature;
  private String idealMoisture;

  /**
   * Constructs a new PlantSpecies with the given name, care instructions,
   * ideal temperature, and ideal moisture level.
   *
   * @param name             the name of the plant species
   * @param careInstruction  the care instructions for the species
   * @param idealTemperature the ideal temperature range as a string (e.g., "18–25°C")
   * @param idealMoisture    the ideal moisture level as a string (e.g., "40–60%")
   */
  public PlantSpecies(String name, PlantCareInstruction careInstruction,
                      String idealTemperature, String idealMoisture) {
    this.name = name;
    this.careInstruction = careInstruction;
    this.idealTemperature = idealTemperature;
    this.idealMoisture = idealMoisture;
  }

  /**
   * Gets the name of the plant species.
   *
   * @return the species name
   */
  public String getName() {
    return name;
  }

  /**
   * Gets the care instructions associated with this species.
   *
   * @return the care instruction object
   */
  public PlantCareInstruction getCareInstruction() {
    return careInstruction;
  }

  /**
   * Gets the ideal temperature range for this plant species.
   *
   * @return the ideal temperature as a string
   */
  public String getIdealTemperature() {
    return idealTemperature;
  }

  /**
   * Gets the ideal moisture level for this plant species.
   *
   * @return the ideal moisture level as a string
   */
  public String getIdealMoisture() {
    return idealMoisture;
  }
}