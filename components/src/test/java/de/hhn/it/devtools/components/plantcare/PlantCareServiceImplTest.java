package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlantCareServiceImplTest {

    @Mock private MoistureSensor    moistureSensor;
    @Mock private TemperatureSensor temperatureSensor;
    @Mock private ScenarioController scenarioController;
    @Mock private Plant             plant;

    @InjectMocks
    private PlantCareServiceImpl service;

    @BeforeEach
    void init() { when(plant.getName()).thenReturn("Basil"); }

    @Test
    void getCurrentCondition_returnsLiveValues() {
        when(moistureSensor.getCurrentMoisture()).thenReturn(42.5);
        when(temperatureSensor.getCurrentTemperature()).thenReturn(24.8);

        service.registerPlant(plant, moistureSensor, temperatureSensor);

        PlantCondition pc = service.getCurrentCondition(plant);
        assertEquals(24.8, pc.temperature(), 0.0001);
        assertEquals(42.5, pc.moisture(),    0.0001);
    }

    @Test
    void waterPlant_updatesSensor_andPlantState() {
        service.registerPlant(plant, moistureSensor, temperatureSensor);

        doAnswer(inv -> { when(moistureSensor.getCurrentMoisture()).thenReturn(60.0); return null; })
                .when(moistureSensor).water();

        service.waterPlant(plant);

        verify(moistureSensor).water();
        verify(plant).setMoistureLevel(60.0);
    }

    @Test
    void simulate_invokesScenario_andGeneratesData() {
        service.registerPlant(plant, moistureSensor, temperatureSensor);
        when(moistureSensor.generateData()).thenReturn(35.0);
        when(temperatureSensor.generateData()).thenReturn(22.0);

        service.simulate();

        verify(scenarioController).applyScenario(moistureSensor);
        verify(scenarioController).applyScenario(temperatureSensor);
        verify(plant).setMoistureLevel(35.0);
    }
}
