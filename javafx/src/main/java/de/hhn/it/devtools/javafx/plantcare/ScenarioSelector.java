// 📦 Modul: javafx
// Datei: ScenarioSelector.java
package de.hhn.it.devtools.javafx.plantcare;

import javafx.scene.control.ComboBox;
import de.hhn.it.devtools.apis.plantcare.Scenario;

public class ScenarioSelector extends ComboBox<Scenario> {

    public ScenarioSelector() {
        super.getItems().addAll(Scenario.values());
        setValue(Scenario.MILD_AND_MANAGEABLE);
    }
}