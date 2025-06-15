package de.hhn.it.devtools.apis.plantcare;

import java.time.LocalDateTime;

public interface Sensor {
    double generateData();
    LocalDateTime getLastTimestamp();
}