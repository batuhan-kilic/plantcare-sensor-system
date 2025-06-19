package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents a plant species, including its name, care instructions,
 * and ideal environmental conditions such as temperature and moisture level.
 */
public class PlantSpecies {
  private final String name;
  private final PlantCareInstruction careInstruction;
  private final double idealTemperature;
  private final double idealMoisture;

  /**
   * Constructs a new PlantSpecies with the specified attributes.
   *
   * @param name             the name of the plant species
   * @param careInstruction  the care instructions specific to this species
   * @param idealTemperature the ideal temperature for the species (in degrees Celsius)
   * @param idealMoisture    the ideal moisture level for the species (as a percentage)
   */
  public PlantSpecies(String name, PlantCareInstruction careInstruction,
                      double idealTemperature, double idealMoisture) {
    this.name = name;
    this.careInstruction = careInstruction;
    this.idealTemperature = idealTemperature;
    this.idealMoisture = idealMoisture;
  }

  /**
   * Returns the name of the plant species.
   *
   * @return the species name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the care instructions for this plant species.
   *
   * @return the care instruction object
   */
  public PlantCareInstruction getCareInstruction() {
    return careInstruction;
  }

  /**
   * Returns the ideal temperature for this plant species.
   *
   * @return the ideal temperature in degrees Celsius
   */
  public double getIdealTemperature() {
    return idealTemperature;
  }

  /**
   * Returns the ideal moisture level for this plant species.
   *
   * @return the ideal moisture level as a percentage
   */
  public double getIdealMoisture() {
    return idealMoisture;
  }
}
