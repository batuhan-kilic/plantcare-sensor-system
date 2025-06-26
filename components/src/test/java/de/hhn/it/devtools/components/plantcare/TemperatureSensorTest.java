package de.hhn.it.devtools.components.plantcare;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TemperatureSensorTest {

  @Test
  @DisplayName("Temperature should be higher at midday than at midnight")
  void skipHoursAffectsTemperatureCycle() {
    TemperatureSensor sensor = new TemperatureSensor(22.0, 6.0, 0.0);

    double midnightTemp = sensor.getCurrentTemperature();

    sensor.skipHours(12);
    double middayTemp = sensor.getCurrentTemperature();

    assertTrue(
        middayTemp > midnightTemp,
        "Midday temperature should be higher than midnight temperature."
    );
    assertEquals(12.0, middayTemp - midnightTemp, 0.001);
  }

  @Test
  @DisplayName("resetToIdeal() should reset the simulation hour to 0")
  void resetToIdealResetsHour() {
    TemperatureSensor sensor = new TemperatureSensor(22.0, 6.0, 0.0);
    double initialTemp = sensor.getCurrentTemperature();

    sensor.skipHours(6);
    double laterTemp = sensor.getCurrentTemperature();

    sensor.resetToIdeal();
    double resetTemp = sensor.getCurrentTemperature();

    assertTrue(
        laterTemp != initialTemp,
        "Temperature should have changed after skipping hours."
    );
    assertEquals(
        initialTemp,
        resetTemp,
        0.001,
        "Temperature after reset should match the initial temperature."
    );
  }

  @Test
  @DisplayName("generateData() should return a value within the expected range")
  void generateDataReturnsValueInExpectedRange() {
    double average = 20.0;
    double amplitude = 5.0;
    TemperatureSensor sensor = new TemperatureSensor(average, amplitude, 0.0);

    for (int i = 0; i < 24; i++) {
      double temp = sensor.generateData();
      assertTrue(
          temp >= average - amplitude && temp <= average + amplitude,
          "Temperature should be within [15, 25], but was " + temp
      );
    }
  }
}