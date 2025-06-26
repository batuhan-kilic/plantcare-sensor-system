package de.hhn.it.devtools.components.plantcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoistureSensorTest {

  private MoistureSensor sensor;

  @BeforeEach
  void setUp() {
    sensor = new MoistureSensor(100.0, 0.5, 1.0, 0.0);
  }

  @Test
  @DisplayName("generateData() should return a value between 0 and 100")
  void generateDataValueIsBetweenZeroAndHundred() {
    for (int i = 0; i < 200; i++) {
      double value = sensor.generateData();
      assertTrue(
          value >= 0.0 && value <= 100.0,
          "Moisture should be in [0, 100], but was " + value
      );
    }
    assertEquals(0.0, sensor.getCurrentMoisture());
  }

  @Test
  @DisplayName(
      "Moisture loss should be greater at midday than at midnight"
  )
  void skipHoursAffectsEvaporationRate() {
    MoistureSensor nightSensor = new MoistureSensor(100.0, 0.5, 1.0, 0.0);

    double initialNightMoisture = nightSensor.generateData();
    double finalNightMoisture = nightSensor.generateData();
    double nightLoss = initialNightMoisture - finalNightMoisture;

    MoistureSensor daySensor = new MoistureSensor(100.0, 0.5, 1.0, 0.0);

    daySensor.skipHours(12);
    double initialDayMoisture = daySensor.generateData();
    double finalDayMoisture = daySensor.generateData();
    double dayLoss = initialDayMoisture - finalDayMoisture;

    assertTrue(
        dayLoss > nightLoss,
        String.format(
            "Moisture loss at midday (%.4f) should be greater than at night (%.4f)",
            dayLoss,
            nightLoss
        )
    );
  }

  @Test
  @DisplayName("water() should reset moisture to 100%")
  void waterResetsMoistureToFull() {
    sensor.generateData();
    sensor.generateData();

    sensor.water();

    assertEquals(
        100.0,
        sensor.getCurrentMoisture(),
        "Moisture should be 100% after watering."
    );
  }

  @Test
  @DisplayName("water(target) should set moisture to the target value")
  void waterWithTargetSetsMoisture() {
    sensor.water(85.5);
    assertEquals(
        85.5,
        sensor.getCurrentMoisture(),
        "Moisture should be set to the target value."
    );
  }

  @Test
  @DisplayName("water(target) should not exceed 100%")
  void waterWithTargetDoesNotExceedMax() {
    sensor.water(120.0);
    assertEquals(
        100.0,
        sensor.getCurrentMoisture(),
        "Moisture should be capped at 100% even if target is higher."
    );
  }
}