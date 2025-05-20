// Datei: TimeManager.java
package de.hhn.it.devtools.apis.plantcare;

import java.util.Timer;
import java.util.TimerTask;

public class TimeManager {
    private final Timer timer = new Timer();

    public void startSimulation(Runnable onTick) {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                onTick.run();
            }
        }, 0, 1000); // 1 Sekunde = 1 Tag
    }
}