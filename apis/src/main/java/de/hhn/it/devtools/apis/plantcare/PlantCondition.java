package de.hhn.it.devtools.apis.plantcare;

/**
 * Aktueller Zustand einer Pflanze
 */

public record PlantCondition(double Temperature, double moisture, double light) {}
