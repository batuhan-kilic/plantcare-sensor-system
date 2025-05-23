package de.hhn.it.devtools.apis.plantcare;

import java.util.List;

/**
 * Fassade zur Verwaltung und Überwachung von der Pflanze
 * */

public interface PlantCareService {

  /**
   * Registriert eine Pflanze.
   *
   * @param plant die zu überwachende Pflanze
   * @param config die Konfiguration der Sensoren
   */
  void registerPlant(Plant plant, PlantCareSensor config);

  /**
   * Liefert die simulierten Sensordaten für eine Pflanze.
   *
   * @param plant die betroffene Pflanze
   * @return der aktuelle Zustand der Pflanze
   */
  PlantCondition getCurrentCondition(Plant plant);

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
   * Liefert eine Liste von Pflegehinweisen basierend auf aktuellen Abweichungen.
   *
   * @param plant die betroffene Pflanze
   * @param current aktuelle Sensordaten
   * @param ideal ideale Umweltbedingungen
   * @return Liste von Tipps zur Pflanzenpflege
   */
  List<String> getCareTips(Plant plant,PlantCondition current, IdealCondition ideal);
}
