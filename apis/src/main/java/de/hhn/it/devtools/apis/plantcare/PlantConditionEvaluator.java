package de.hhn.it.devtools.apis.plantcare;

public class PlantConditionEvaluator {
    public enum ConditionLevel {
        GREEN, YELLOW, RED
    }

    public ConditionLevel evaluateMoistureLevel(Plant plant) {
        double value = plant.getMoistureLevel();
        double min = plant.getSpecies().getCareInstruction().getMinMoisture();

        if (value < min - 10) {
            return ConditionLevel.RED;
        } else if (value < min) {
            return ConditionLevel.YELLOW;
        } else {
            return ConditionLevel.GREEN;
        }
    }
}