package de.hhn.it.devtools.apis.plantcare;

/**
 * Beschreibt die idealen Bedingungen für eine Pflanze
 *
 * @param maxTemperature maximale ideale temperatur.
 * @param minTemperature minimale ideale temperatur.
 * @param idealMoisture ideale Feuchtigkeit.
 * @param idealLight ideale Helligkeit.
 */

public record IdealCondition(
    double maxTemperature, double minTemperature, double idealMoisture, double idealLight) {
}
