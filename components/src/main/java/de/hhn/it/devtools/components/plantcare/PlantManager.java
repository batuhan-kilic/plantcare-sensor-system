package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.util.*;

public class PlantManager {
    private final Map<Plant, PlantCareServiceImpl> plantServices = new LinkedHashMap<>();

    public void addPlant(Plant plant) {
        plantServices.put(plant, new PlantCareServiceImpl(plant, new MoistureSensor()));
    }

    public Collection<Plant> getAllPlants() {
        return plantServices.keySet();
    }

    public PlantCareServiceImpl getServiceFor(Plant plant) {
        return plantServices.get(plant);
    }

    public void simulateAll() {
        for (PlantCareServiceImpl service : plantServices.values()) {
            service.simulateDay();
        }
    }
}