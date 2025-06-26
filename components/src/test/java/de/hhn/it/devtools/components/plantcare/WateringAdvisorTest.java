package de.hhn.it.devtools.components.plantcare;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WateringAdvisorTest {

  private WateringAdvisor advisor;
  private Plant testPlant;
  private static final double MIN_MOISTURE_THRESHOLD = 40.0;

  @BeforeEach
  void setUp() {
    advisor = new WateringAdvisor();
    PlantCareInstruction care = new PlantCareInstruction(
        MIN_MOISTURE_THRESHOLD,
        10
    );
    PlantSpecies species = new PlantSpecies("Test Species", care, 20, 30, 50);
    testPlant = new Plant("My Test Plant", species, "Shelf");
  }

  @Test
  @DisplayName("shouldWater returns true when moisture is below threshold")
  void shouldWater_True_WhenMoistureIsLow() {
    testPlant.setMoistureLevel(MIN_MOISTURE_THRESHOLD - 10); // 30.0
    assertTrue(
        advisor.shouldWater(testPlant),
        "Should advise watering when moisture is low."
    );
  }

  @Test
  @DisplayName("shouldWater returns false when moisture is above threshold")
  void shouldWater_False_WhenMoistureIsHigh() {
    testPlant.setMoistureLevel(MIN_MOISTURE_THRESHOLD + 10); // 50.0
    assertFalse(
        advisor.shouldWater(testPlant),
        "Should not advise watering when moisture is sufficient."
    );
  }

  @Test
  @DisplayName("shouldWater returns false when moisture is exactly at threshold")
  void shouldWater_False_WhenMoistureIsAtThreshold() {
    testPlant.setMoistureLevel(MIN_MOISTURE_THRESHOLD); // 40.0
    assertFalse(
        advisor.shouldWater(testPlant),
        "Should not advise watering when moisture is exactly at the threshold."
    );
  }
}