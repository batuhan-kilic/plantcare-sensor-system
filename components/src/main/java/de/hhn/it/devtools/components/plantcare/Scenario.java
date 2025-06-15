package de.hhn.it.devtools.components.plantcare;

public enum Scenario {
    DESERT_OF_DOOM("Desert of Doom", 5.0),
    MILD_AND_MANAGEABLE("Mild & Manageable", 0.0),
    TSUNAMI_TUESDAY("Tsunami Tuesday", -5.0),
    GREAT_INDOOR_TORNADO("Great Indoor Tornado", -2.0),
    MIDNIGHT_MELODRAMA("Midnight Melodrama", -1.0);

    private final String displayName;
    private final double moistureDelta;

    Scenario(String displayName, double moistureDelta) {
        this.displayName = displayName;
        this.moistureDelta = moistureDelta;
    }

    public String getDisplayName() { return displayName; }
    public double getMoistureDelta() { return moistureDelta; }

    @Override
    public String toString() {
        return displayName;
    }
}

