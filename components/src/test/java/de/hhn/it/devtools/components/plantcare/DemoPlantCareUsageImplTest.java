package de.hhn.it.devtools.components.plantcare;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class DemoPlantCareUsageImplTest {

    @Test
    void skipHours_updatesHour_withWrapAround() {
        DemoPlantCareUsageImpl demo = new DemoPlantCareUsageImpl();

        demo.skipHours(5);
        assertEquals(5, demo.getCurrentHour());

        demo.skipHours(20);   // 5 + 20 = 25 → 1
        assertEquals(1, demo.getCurrentHour());

        demo.skipHours(-2);   // 1 - 2 = -1 → 23
        assertEquals(23, demo.getCurrentHour());
    }

    @Test
    void reset_restoresInitialState() {
        DemoPlantCareUsageImpl demo = new DemoPlantCareUsageImpl();
        demo.skipHours(13);

        double tempBefore  = demo.getCurrentTemperature();
        double moistBefore = demo.getCurrentMoisture();

        demo.reset();

        assertEquals(0, demo.getCurrentHour());
        // Sensorwerte sollten nach dem Reset wieder am Idealwert liegen
        assertNotEquals(tempBefore,  demo.getCurrentTemperature(), 0.0001);
        assertNotEquals(moistBefore, demo.getCurrentMoisture(),    0.0001);
    }
}
