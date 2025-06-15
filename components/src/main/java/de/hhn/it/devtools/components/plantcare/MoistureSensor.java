package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * MoistureSensor simuliert einen Bodenfeuchtigkeitssensor, welcher stündlich einen
 * Messwert zwischen 0 % (völlig trocken) und 100 % (gesättigt) liefert.
 * Jeder Aufruf der generateData()-Methode entspricht einer Stunde
 * in der Simulation.
 *
 * <ul>
 *    Die Feuchtigkeit sinkt um
 *    eine konfigurierbare Basisverdunstung sowie eine tageszeitabhängige
 *    Zusatzkomponente (Sinus: mittags größter, nachts kleinster Wasserverlust).
 *    Um die Messwerte natürlicher wirken zu lassen, wird ein kleiner,
 *    zufälliger Rauschanteil hinzugefügt.
 *    Über den Konstruktor lassen sich Startfeuchtigkeit, Basisverdunstung, Tagesamplitude,
 *    Rauschstärke und Zufallsquelle leicht an verschiedenste Szenarien anpassen.
 * </ul>
 * <p>
 * Für unser Usecase: Einfacher Standardkonstruktor.
 */
public class MoistureSensor implements Sensor {

  private final double baseDrop;
  private final double dailyAmplitude;
  private final double maxNoise;
  private final double minValue;
  private final Random random = new Random();

  private double currentMoisture;
  private int currentHour;
  private LocalDateTime lastTimestamp;

  /**
   * @param initial   Startwert in %
   * @param baseDrop  Basisverdunstung pro Stunde in %
   * @param amplitude zusätzliche Verdunstung (Sinus) in %
   * @param noise     Zufallsanteil (0 – noise %)
   */
  public MoistureSensor(double initial, double baseDrop, double amplitude, double noise) {
    this.currentMoisture = initial;
    this.baseDrop = baseDrop;
    this.dailyAmplitude = amplitude;
    this.maxNoise = noise;
    this.minValue = 0.0;
  }

  /**
   * Voreinstellung: 100 % Startwert, 0,5 % +- 0,3 % pro Stunde.
   */
  public MoistureSensor() {
    this.currentMoisture = 100;
    this.baseDrop = 0.5;
    this.dailyAmplitude = 1.0;
    this.maxNoise = 0.3;
    this.minValue = 0.0;
  }

  /**
   * Liefert den nächsten stündlichen Messwert.
   * Nach 24 Aufrufen liegt ein kompletter Tagesverlauf vor.
   *
   * @return Bodenfeuchte in %
   */
  @Override
  public double generateData() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double evap = baseDrop + dailyAmplitude * Math.sin(angle);

    double noise = (random.nextDouble() - 0.5) * 2 * maxNoise;

    double loss = Math.max(0, evap + noise);

    currentMoisture = Math.max(0, currentMoisture - loss);
    lastTimestamp = LocalDateTime.now();

    currentHour = (currentHour + 1) % 24;
    return currentMoisture;
  }

  /**
   * Setzt den Sensorwert auf 100 %, als ob die Pflanze gegossen wurde.
   */
  public void water() {
    currentMoisture = 100.0;
  }

  /**
   * Gießt bis zu einem gewünschten Wert, aber nie über 100 %.
   */
  public void water(double target) {
    currentMoisture = Math.min(100.0, target);
  }

  /**
   * Überspringt beliebig viele Stunden, ohne Zwischenwerte zu erzeugen.
   */
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Ermöglicht der UI, den aktuellen Wert abzurufen, ohne eine Stunde zu simulieren.
   */
  public double getCurrentMoisture() {
    lastTimestamp = LocalDateTime.now();
    return currentMoisture;
  }

  /**
   * @return the timestamp of the last generated or fetched reading
   */
  public LocalDateTime getLastTimestamp() {
    return lastTimestamp;
  }
}