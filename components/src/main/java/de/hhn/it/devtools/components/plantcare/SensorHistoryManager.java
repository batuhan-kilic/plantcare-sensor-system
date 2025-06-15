package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import java.util.*;

public class SensorHistoryManager {
    private final Map<Plant, List<SensorData>> moistureHistory = new HashMap<>();

    public void recordMoisture(Plant plant, double value) {
        moistureHistory.putIfAbsent(plant, new ArrayList<>());
        moistureHistory.get(plant).add(new SensorData(value));
    }

    public List<SensorData> getMoistureHistory(Plant plant) {
        return moistureHistory.getOrDefault(plant, List.of());
    }
}
