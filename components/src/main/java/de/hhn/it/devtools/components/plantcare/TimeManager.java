package de.hhn.it.devtools.components.plantcare;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Manages simulation time by triggering a periodic action.
 * <p>
 * In the context of the plant care simulation, this class is used to simulate
 * the passing of time, where each tick represents one simulated day.
 */
public class TimeManager {
  private final Timer timer = new Timer();

  /**
   * Starts the simulation timer.
   * <p>
   * The provided {@code onTick} action will be executed once every second,
   * representing the passage of one simulated day per real-time second.
   *
   * @param onTick the action to perform on each simulation tick
   */
  public void startSimulation(Runnable onTick) {
    timer.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        onTick.run();
      }
    }, 0, 1000); // 1 second = 1 simulated day
  }
}