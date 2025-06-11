package de.hhn.it.devtools.apis.plantcare;

import java.util.List;

/**
 * Fassade zur Verwaltung und Überwachung von der Pflanze
 * */

public interface PlantCareService {

  /**
   * Registriert eine Pflanze.
   *
   * @param plant       die zu überwachende Pflanze
   * @param moisture    die Konfiguration des Feuchtigkeitssensors
   * @param temperature die Konfiguration des Temperatursensors
   */
  void registerPlant(Plant plant, Sensor moisture, Sensor temperature);

  /**
   * Liefert die simulierten Sensordaten für eine Pflanze.
   *
   * @return der aktuelle Zustand der Pflanze
   */
  PlantCondition getCurrentCondition();

  /**
   * Prüft, ob sich der Zustand innerhalb der idealen Werte befindet.
   *
   * @param current aktuelle Sensordaten
   * @param ideal ideale Umweltbedingungen
   * @return true, wenn die Pflanze gesund ist; sonst false
   */
  boolean isHealthy(PlantCondition current, IdealCondition ideal);

  /**
   * Gibt eine Liste von Warnmeldungen zurück, wenn Werte außerhalb der Idealbereiche liegen.
   *
   * @param current aktuelle Sensordaten
   * @param ideal ideale Umweltbedingungen
   * @return Liste von Warnmeldungen
   */
  List<String> getWarnings(PlantCondition current, IdealCondition ideal);

  /**
   * Liefert eine Liste von Pflegehinweisen.
   *
   * @return Liste von Tipps zur Pflanzenpflege
   */
  List<String> getCareTips();

  /**
   * Simuliert einen Schritt z. B. eine Stunde
   */
  void simulate();
}
