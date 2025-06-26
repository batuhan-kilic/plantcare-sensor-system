package de.hhn.it.devtools.components.plantcare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.components.plantcare.PlantConditionEvaluator.ConditionLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlantConditionEvaluatorTest {

  private PlantConditionEvaluator evaluator;
  private Plant testPlant;
  private static final double MIN_MOISTURE = 50.0;

  @BeforeEach
  void setUp() {
    evaluator = new PlantConditionEvaluator();
    PlantCareInstruction care = new PlantCareInstruction(MIN_MOISTURE, 7);
    PlantSpecies species = new PlantSpecies("Test", care, 18, 25, 60);
    testPlant = new Plant("My Plant", species, "Test Location");
  }

  @Test
  @DisplayName("Should return GREEN when moisture is well above minimum")
  void evaluateMoistureLevel_GreenWhenHigh() {
    testPlant.setMoistureLevel(MIN_MOISTURE + 20); // 70.0
    assertEquals(ConditionLevel.GREEN, evaluator.evaluateMoistureLevel(testPlant));
  }

  @Test
  @DisplayName("Should return GREEN when moisture is exactly at minimum")
  void evaluateMoistureLevel_GreenAtMinimum() {
    testPlant.setMoistureLevel(MIN_MOISTURE); // 50.0
    assertEquals(ConditionLevel.GREEN, evaluator.evaluateMoistureLevel(testPlant));
  }

  @Test
  @DisplayName("Should return YELLOW when moisture is just below minimum")
  void evaluateMoistureLevel_YellowWhenSlightlyLow() {
    testPlant.setMoistureLevel(MIN_MOISTURE - 5); // 45.0
    assertEquals(
        ConditionLevel.YELLOW,
        evaluator.evaluateMoistureLevel(testPlant)
    );
  }

  @Test
  @DisplayName("Should return RED when moisture is critically low")
  void evaluateMoistureLevel_RedWhenCriticallyLow() {
    testPlant.setMoistureLevel(MIN_MOISTURE - 15); // 35.0
    assertEquals(ConditionLevel.RED, evaluator.evaluateMoistureLevel(testPlant));
  }

  @Test
  @DisplayName("Should return RED when moisture is exactly at the critical threshold")
  void evaluateMoistureLevel_RedAtCriticalThreshold() {
    testPlant.setMoistureLevel(MIN_MOISTURE - 10); //40.0
    assertEquals(ConditionLevel.RED, evaluator.evaluateMoistureLevel(testPlant));
  }
}