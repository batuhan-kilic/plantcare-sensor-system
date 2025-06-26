package de.hhn.it.devtools.components.plantcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SensorHistoryManagerTest {

  private SensorHistoryManager historyManager;
  private Plant plant1;
  private Plant plant2;

  @BeforeEach
  void setUp() {
    historyManager = new SensorHistoryManager();
    PlantSpecies species = new PlantSpecies(
        "Test Species",
        new PlantCareInstruction(50, 7),
        18,
        25,
        60
    );
    plant1 = new Plant("Plant A", species, "Desk");
    plant2 = new Plant("Plant B", species, "Window");
  }

  @Test
  @DisplayName("getMoistureHistory returns an empty list for a new plant")
  void getHistoryForNewPlantIsEmpty() {
    List<SensorData> history = historyManager.getMoistureHistory(plant1);
    assertNotNull(history, "History should not be null.");
    assertTrue(history.isEmpty(), "History for a new plant should be empty.");
  }

  @Test
  @DisplayName("recordMoisture adds a data point to the plant's history")
  void recordMoistureAddsDataPoint() {
    historyManager.recordMoisture(plant1, 85.5);
    List<SensorData> history = historyManager.getMoistureHistory(plant1);

    assertEquals(1, history.size(), "History should contain one entry.");
    assertEquals(
        85.5,
        history.get(0).getValue(),
        "The recorded value is incorrect."
    );
  }

  @Test
  @DisplayName("Histories for different plants should be kept separate")
  void historiesAreSeparateForDifferentPlants() {
    historyManager.recordMoisture(plant1, 90.0);
    historyManager.recordMoisture(plant2, 80.0);
    historyManager.recordMoisture(plant2, 75.0);

    List<SensorData> history1 = historyManager.getMoistureHistory(plant1);
    List<SensorData> history2 = historyManager.getMoistureHistory(plant2);

    assertEquals(1, history1.size(), "Plant1 history size is incorrect.");
    assertEquals(2, history2.size(), "Plant2 history size is incorrect.");
    assertEquals(90.0, history1.get(0).getValue());
    assertEquals(75.0, history2.get(1).getValue());
  }
}