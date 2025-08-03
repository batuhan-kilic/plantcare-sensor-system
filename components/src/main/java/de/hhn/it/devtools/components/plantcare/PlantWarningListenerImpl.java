package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantWarningListener;
import java.util.List;

public class PlantWarningListenerImpl implements PlantWarningListener {
  /**
   * Wird aufgerufen, wenn für die angegebene Pflanze mindestens eine Warnung vorliegt.
   *
   * @param plant    die Pflanze, die betroffen ist
   * @param warnings die Liste der generierten Warntextzeilen
   */
  @Override
  public void onWarning(Plant plant, List<String> warnings) {

  }
}
