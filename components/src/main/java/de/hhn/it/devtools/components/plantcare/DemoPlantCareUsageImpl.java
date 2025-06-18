package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;

/**
 * Concrete implementation of the DemoControlFacade interface.
 * This class simulates the passage of time and provides access to simulated sensor values.
 */
public class DemoPlantCareUsageImpl implements DemoControlFacade {

  private final TemperatureSensor temperatureSensor;
  private final MoistureSensor moistureSensor;
  private int simulatedHour;

  /**
   * Creates a new instance with default sensors and hour set to 0.
   */
  public DemoPlantCareUsageImpl() {
    this.temperatureSensor = new TemperatureSensor();
    this.moistureSensor = new MoistureSensor();
    this.simulatedHour = 0;
  }

  @Override
  public void skipHours(int hours) {
    temperatureSensor.skipHours(hours);
    moistureSensor.skipHours(hours);
    simulatedHour = (simulatedHour + hours) % 24;
    if (simulatedHour < 0) {
      simulatedHour += 24;
    }
  }

  @Override
  public void reset() {
    temperatureSensor.skipHours(-simulatedHour);
    moistureSensor.water();
    simulatedHour = 0;
  }

  @Override
  public int getCurrentHour() {
    return simulatedHour;
  }

  @Override
  public double getCurrentTemperature() {
    return temperatureSensor.getCurrentTemperature();
  }

  @Override
  public double getCurrentMoisture() {
    return moistureSensor.getCurrentMoisture();
  }
}
