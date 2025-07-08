// src/main/java/de/hhn/it/devtools/javafx/plantcare/SliderLabelFormatter.java
package de.hhn.it.devtools.javafx.plantcare;

import javafx.util.StringConverter;

public class SliderLabelFormatter extends StringConverter<Double> {

    private final String[] labels;
    public SliderLabelFormatter(String... labels) {
        this.labels = labels;
    }

    @Override
    public String toString(Double val) {
        int i = val.intValue();
        if (i >= 0 && i < labels.length) return labels[i];
        return "";
    }

    @Override
    public Double fromString(String string) {
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals(string)) return (double)i;
        }
        return 0.0;
    }
}
