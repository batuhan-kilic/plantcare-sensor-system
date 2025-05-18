package de.hhn.it.devtools.apis.plantcare;

import java.util.Random;

public class EnviromentController {
  private boolean isNight = false;
  private boolean isStorm = false;
  private boolean isWatered = false;
  private final Random random = new Random();

  public void toogleNight() {
    isNight = !isNight;
  }

  public void toogleStorm() {
    isStorm = !isStorm;
  }

  public void Water() {
    isWatered = true;
  }

  public void resetWater() {
    isWatered = false;
  }

  public double modifyLight(double baseLight) {
    if (isNight) {return baseLight * 0.5;}
    if (isStorm) {return baseLight * 0.2;}
    return baseLight;
  }

  public double modifyMoisture(double baseMoisture) {
    if (isWatered) return Math.min(100.0, baseMoisture + 30 + random.nextDouble() * 10);
    return baseMoisture;
  }

  public boolean isNight() {
    return isNight;
  }
  public boolean isStorm() {
    return isStorm;
  }
  public boolean isWatered() {
    return isWatered;
  }
}
