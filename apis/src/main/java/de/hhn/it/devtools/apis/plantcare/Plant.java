package de.hhn.it.devtools.apis.plantcare;
/**
 * Repräsentiert eine Pflanze, die gepflegt und überwacht werden soll.
 *
 * @param name der Name der Pflanze
 */
public record Plant(String name) {

  public Plant {
    if (name == null  || name.isBlank()) {
      throw new IllegalArgumentException("Name darf nicht leer sein!");
    }
  }

  @Override
  public String toString() {
    return name;
  }
}
