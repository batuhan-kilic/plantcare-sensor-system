package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlantCareServiceImplTest {

    /* ------------  minimale Sensor-Stubs ------------------------------- */
    static final class StubMoistureSensor extends MoistureSensor {
        private double current = 40.0;
        private boolean watered = false;

        /** liefert den jeweils aktuellen Wert */
        @Override public double getCurrentMoisture() { return current; }

        /** Simulation: gibt aktuellen Wert zurück */
        @Override public double generateData() { return current; }

        /** wird im Test aufgerufen, setzt Wert auf 60 % */
        @Override public void water() {
            watered = true;
            current = 60.0;
        }

        /** Methode mit Parameter überschreiben */
        @Override
        public void water(double idealMoisture) {
            watered = true;
            current = idealMoisture;
        }

        @Override public void skipHours(int h) { /* für diese Tests egal */ }

        /* Prüfhilfe */
        boolean wasWaterCalled() { return watered; }
    }

    static final class StubTemperatureSensor extends TemperatureSensor {
        private double current = 22.0;

        @Override public double getCurrentTemperature() { return current; }

        @Override public double generateData() { return current; }

        @Override public void skipHours(int h) { /* ignorieren */ }
    }

    /* ------------  minimaler Plant-Stub -------------------------------- */
    static final class StubPlant extends Plant {
        StubPlant(String name) {
            super(name,
                new PlantSpecies("StubSpecies",
                    new PlantCareInstruction(0.5, 3),
                    15.0,
                    25.0,
                    60.0),
                "");
        }
    }


    /* ------------  Test-Fixtures -------------------------------------- */
    private StubMoistureSensor moistureSensor;
    private StubTemperatureSensor temperatureSensor;
    private ScenarioController scenarioController;
    private PlantCareServiceImpl service;
    private StubPlant plant;

    @BeforeEach
    void setUp() {
        moistureSensor = new StubMoistureSensor();
        temperatureSensor = new StubTemperatureSensor();
        scenarioController = new ScenarioController();
        service = new PlantCareServiceImpl(scenarioController);

        plant = new StubPlant("Basil");
        service.registerPlant(plant, moistureSensor, temperatureSensor);
    }

    /* ---------------------  Tests  ------------------------------------ */

    @Test
    void getCurrentCondition_returnsLiveValues() {
        PlantCondition cond = service.getCurrentCondition(plant);

        assertEquals(22.0, cond.temperature(), 0.0001);
        assertEquals(40.0, cond.moisture(), 0.0001);
    }

    @Test
    void waterPlant_updatesSensor_andPlantState() {
        service.waterPlant(plant);

        // Sensor wurde wirklich bewässert
        assertTrue(moistureSensor.wasWaterCalled());

        // Plant-Objekt hat den neuen Wert bekommen
        assertEquals(moistureSensor.getCurrentMoisture(), plant.getMoistureLevel(), 0.0001);
    }

    @Test
    void simulate_updatesPlantWithGeneratedData() {
        moistureSensor.current = 35.0;   // neuer Messwert

        service.simulate();

        assertEquals(35.0, plant.getMoistureLevel(), 0.0001);
    }
}
