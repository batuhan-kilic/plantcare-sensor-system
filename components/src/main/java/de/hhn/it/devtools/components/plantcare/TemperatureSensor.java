package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * TemperatureSensor simuliert einen realen Temperatursensor, welcher stündlich einen Messwert
 * liefert. Jeder Aufruf der generateData()-Methode gilt als eine Stunde in der Simulation.
 *
 * <ul>
 *    Der Temperaturverlauf innerhalb von 24 Stunden folgt einer
 *    Sinuskurve: Das Tagesmaximum liegt standardmäßig gegen 16 Uhr,
 *    das Minimum kurz vor 4 Uhr.
 *    Um die Messwerte natürlicher wirken zu lassen, wird ein kleiner,
 *    zufälliger Rauschanteil hinzugefügt.
 *    Über den Konstruktor lassen sich Mittelwert, Amplitude und
 *    Rauschstärke leicht an verschiedenen Szenarien anpassen.
 * </ul>
 * <p>
 * Für unser Usecase: Standardkonstruktor für einen Raum.
 */
public class TemperatureSensor implements Sensor {
  private double averageTemperature;
  private final double amplitude;
  private final double maxNoise;

  private int currentHour;
  private LocalDateTime lastTimestamp;
  private final Random rand = new Random();

  /**
   * Erstellt einen Sensor mit 22 °C +- 6 °C und +- 0,5 °C Rauschen.
   */
  public TemperatureSensor() {
    this(22.0, 6.0, 0.5);
  }

  /**
   * Vollparametrisierter Konstruktor.
   *
   * @param averageTemperature Tagesmittel (°C)
   * @param amplitude          Abstand vom Mittelwert zum Tagesmaximum bzw. -minimum (°C)
   * @param maxNoise           maximale zufällige Abweichung (+- °C)
   */
  public TemperatureSensor(double averageTemperature, double amplitude, double maxNoise) {
    this.averageTemperature = averageTemperature;
    this.amplitude = amplitude;
    this.maxNoise = maxNoise;
  }

  /**
   * Liefert den nächsten stündlichen Messwert.
   * Nach 24 Aufrufen liegt ein kompletter Tag vor.
   *
   * @return Temperatur in °C
   */
  @Override
  public double generateData() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double base = averageTemperature + amplitude * Math.sin(angle);
    double noise = (rand.nextDouble() - 0.5) * 2 * maxNoise;

    lastTimestamp = LocalDateTime.now();
    currentHour = (currentHour + 1) % 24;

    return base + noise;
  }

  /**
   * Überspringt eine beliebige Anzahl Stunden, ohne Zwischenwerte zu
   * erzeugen – praktisch für Tests oder um die Simulation „vorzuspulen“.
   *
   * @param hours Anzahl der zu überspringenden Stunden (kann negativ sein)
   */
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Gibt die aktuelle Temperatur zurück, ohne die Simulation voranzutreiben.
   *
   * @return die Temperatur in °C
   */
  public double getCurrentTemperature() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double base = averageTemperature + amplitude * Math.sin(angle);
    double noise = (rand.nextDouble() - 0.5) * 2 * maxNoise;

    lastTimestamp = LocalDateTime.now();
    return base + noise;
  }

  /**
   *  @return the timestamp of the last generated or fetched reading.
   */
  public LocalDateTime getLastTimestamp(){
    return lastTimestamp;
  }
}
