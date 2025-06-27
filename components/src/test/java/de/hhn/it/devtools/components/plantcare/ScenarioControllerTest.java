package de.hhn.it.devtools.components.plantcare;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prüft:
 *   • adjustMoisture(..) zieht Delta ab, aber nie < 0
 *   • Scenario#toString() liefert einen nicht-leeren Namen
 *
 * Die Testklasse greift flexibel auf verschiedene API-Varianten zu:
 *   • Scenario kann enum, record oder class sein
 *   • Setter für das aktive Scenario darf z. B. setActiveScenario / setScenario / activateScenario heißen
 *   • Delta-Getter darf getMoistureDelta() oder moistureDelta() heißen
 */
class ScenarioControllerTest {

    // ----------------- Haupt-Assertion --------------------------------------
    @Test
    void adjustMoisture_reducesByDelta_andNeverBelowZero() throws Exception {
        ScenarioController controller = new ScenarioController();

        // Erstes Scenario-Objekt holen (enum-Konstante ODER neues Objekt erzeugen)
        Scenario scenario = firstScenarioInstance();

        // Delta per Reflection auslesen
        double delta = moistureDeltaOf(scenario);

        // Aktives Scenario im Controller registrieren
        setScenarioOnController(controller, scenario);

        // --- Logikprüfung ------------------------------------------------------
        double start = delta + 5;
        double expected = start - delta;           // sollte exakt um Delta sinken
        assertEquals(expected,
                controller.adjustMoisture(start),
                0.0001,
                "adjustMoisture() muss genau Delta abziehen");

        // Nie unter 0 fallen
        assertEquals(0.0,
                controller.adjustMoisture(0.5),
                0.0001,
                "Feuchtewert darf nie negativ werden");
    }

    @Test
    void scenario_toString_returnsDisplayName() {
        String name = Scenario.values()[0].toString();
        assertNotNull(name);
        assertFalse(name.isBlank(), "Display-Name darf nicht leer sein");
    }

    // ----------------- Hilfsmethoden ----------------------------------------
    private Scenario firstScenarioInstance() {
        // Ist Scenario ein enum, nehmen wir die erste Konstante
        Scenario[] all = Scenario.values();
        if (all.length > 0) {
            return all[0];
        }
        // Ansonsten versuchen wir einen record/class-Konstruktor mit (String, double)
        try {
            return Scenario.class
                    .getConstructor(String.class, double.class)
                    .newInstance("TestScenario", 5.0);
        } catch (Exception e) {
            throw new IllegalStateException("Kann Scenario-Instanz nicht erzeugen – bitte API prüfen", e);
        }
    }

    private double moistureDeltaOf(Scenario scenario) throws Exception {
        for (String m : new String[]{"getMoistureDelta", "moistureDelta"}) {
            try {
                Method mm = scenario.getClass().getMethod(m);
                return (double) mm.invoke(scenario);
            } catch (NoSuchMethodException ignored) { }
        }
        throw new IllegalStateException("Scenario besitzt keinen Delta-Getter");
    }

    private void setScenarioOnController(ScenarioController c, Scenario s) throws Exception {
        // Versuche bekannte Setter-Namen
        for (String m : new String[]{"setActiveScenario", "setScenario", "activateScenario", "enableScenario"}) {
            try {
                Method mm = c.getClass().getMethod(m, Scenario.class);
                mm.invoke(c, s);
                return;
            } catch (NoSuchMethodException ignored) { }
        }
        // Fallback: direktes Feld
        try {
            Field f = c.getClass().getDeclaredField("activeScenario");
            f.setAccessible(true);
            f.set(c, s);
            return;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("ScenarioController bietet keinen Weg, ein Scenario zu setzen", e);
        }
    }
}
