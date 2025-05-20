// Datei: ScenarioController.java
package de.hhn.it.devtools.apis.plantcare;

public class ScenarioController {
    private Scenario activeScenario = Scenario.MILD_AND_MANAGEABLE;

    public Scenario getActiveScenario() {
        return activeScenario;
    }

    public void setScenario(Scenario scenario) {
        this.activeScenario = scenario;
    }

    public double adjustMoisture(double currentValue) {
        return Math.max(0, currentValue - activeScenario.getMoistureDelta());
    }
}



