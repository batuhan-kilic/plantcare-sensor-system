package de.hhn.it.devtools.apis.plantcare;

/**
 * Repräsentiert eine Pflanzenart mit Namen, Pflegeanweisung
 * und idealen Umweltbedingungen (Temperaturbereich und Feuchtigkeit).
 */
public class PlantSpecies {
  private final String name;
  private final PlantCareInstruction careInstruction;

  // Neu: minimaler und maximaler Idealwert für die Temperatur
  private final double minIdealTemperature;
  private final double maxIdealTemperature;

  // weiterhin ein einzelner Soll‐Wert für die Feuchte
  private final double idealMoisture;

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
}
