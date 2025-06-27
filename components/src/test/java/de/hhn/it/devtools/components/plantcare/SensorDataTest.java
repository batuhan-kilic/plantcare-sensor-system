package de.hhn.it.devtools.components.plantcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SensorDataTest {

  @Test
  @DisplayName("Constructor should set value and a recent timestamp")
  void constructorSetsValueAndTimestamp() {
    LocalDateTime before = LocalDateTime.now();
    SensorData sensorData = new SensorData(42.5);
    LocalDateTime after = LocalDateTime.now();

    assertEquals(42.5, sensorData.getValue());

    assertNotNull(sensorData.getTimestamp());
    assertTrue(
        !sensorData.getTimestamp().isBefore(before) &&
            !sensorData.getTimestamp().isAfter(after),
        "Timestamp should be the time of creation."
    );
  }
}