package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents a plant species with its name, care instructions,
 * and ideal environmental conditions (Temperaturbereich und Feuchte).
 */
public class PlantSpecies {
  private final String name;
  private final PlantCareInstruction careInstruction;
  private final double minIdealTemperature;   // untere Grenze des idealen Temperaturbereichs (°C)
  private final double maxIdealTemperature;   // obere Grenze des idealen Temperaturbereichs (°C)
  private final double idealMoisture;         // empfohlener Feuchtigkeitswert (% rF)

  /**
   * @param name                  der Name der Pflanzenart
   * @param careInstruction       spezifische Pflegeanweisung
   * @param minIdealTemperature   untere Grenze des idealen Temperaturbereichs (°C)
   * @param maxIdealTemperature   obere Grenze des idealen Temperaturbereichs (°C)
   * @param idealMoisture         empfohlener Feuchtigkeitswert (% rF)
   */
  public PlantSpecies(String name,
                      PlantCareInstruction careInstruction,
                      double minIdealTemperature,
                      double maxIdealTemperature,
                      double idealMoisture) {
    this.name                = name;
    this.careInstruction     = careInstruction;
    this.minIdealTemperature = minIdealTemperature;
    this.maxIdealTemperature = maxIdealTemperature;
    this.idealMoisture       = idealMoisture;
  }

  public String getName() {
    return name;
  }

  public PlantCareInstruction getCareInstruction() {
    return careInstruction;
  }

  /**
   * @return untere Grenze des idealen Temperaturbereichs in °C
   */
  public double getMinIdealTemperature() {
    return minIdealTemperature;
  }

  /**
   * @return obere Grenze des idealen Temperaturbereichs in °C
   */
  public double getMaxIdealTemperature() {
    return maxIdealTemperature;
  }

  /**
   * @return empfohlener Feuchtigkeitswert in % relativer Feuchte
   */
  public double getIdealMoisture() {
    return idealMoisture;
  }

  /**
   * Überschreibt toString, damit in der UI (ComboBox) der Pflanzenname angezeigt wird.
   */
  @Override
  public String toString() {
    return name;
  }
}
