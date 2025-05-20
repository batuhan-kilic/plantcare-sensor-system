// 📦 Modul: javafx
// Datei: PlantManagerSingleton.java
package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.util.*;

public class PlantManagerSingleton {
    private static PlantManagerSingleton instance;
    private final Map<Plant, PlantCareServiceImpl> plantServices = new LinkedHashMap<>();

    private PlantManagerSingleton() {}

    public static PlantManagerSingleton getInstance() {
        if (instance == null) {
            instance = new PlantManagerSingleton();
        }
        return instance;
    }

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

    public void removePlant(Plant plant) {
        plantServices.remove(plant);
    }
}