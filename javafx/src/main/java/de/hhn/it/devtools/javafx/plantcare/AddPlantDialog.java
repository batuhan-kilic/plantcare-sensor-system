package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

public class AddPlantDialog extends Dialog<Plant> {
    private TextField nameField;
    private TextField speciesField;
    private TextField minMoistureField;
    private TextField intervalField;
    private TextField tempField;
    private TextField moistureTextField;
    private TextField lightField;
    private TextField locationField;

    public AddPlantDialog() {
        setTitle("Neue Pflanze hinzufügen");
        setHeaderText("Bitte Pflanzendaten eingeben:");

        ButtonType addButtonType = new ButtonType("Hinzufügen", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        locationField = new TextField();
        tempField = new TextField();
        moistureTextField = new TextField();
        lightField = new TextField();
        nameField = new TextField();
        speciesField = new TextField();
        minMoistureField = new TextField();
        intervalField = new TextField();

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Standort:"), 0, 2);
        grid.add(locationField, 1, 2);
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Art:"), 0, 1);
        grid.add(speciesField, 1, 1);
        grid.add(new Label("Min. Feuchtigkeit:"), 0, 2);
        grid.add(minMoistureField, 1, 2);
        grid.add(new Label("Gießintervall (Tage):"), 0, 3);
        grid.add(intervalField, 1, 3);
        grid.add(new Label("Ideal-Temperatur:"), 0, 4);
        grid.add(tempField, 1, 4);
        grid.add(new Label("Ideal-Feuchtigkeit:"), 0, 5);
        grid.add(moistureTextField, 1, 5);
        grid.add(new Label("Ideal-Licht:"), 0, 6);
        grid.add(lightField, 1, 6);

        getDialogPane().setContent(grid);

        setResultConverter(new Callback<ButtonType, Plant>() {
            @Override
            public Plant call(ButtonType dialogButton) {
                if (dialogButton == addButtonType) {
                    try {
                        String name = nameField.getText();
                        String speciesName = speciesField.getText();
                        double minMoisture = Double.parseDouble(minMoistureField.getText());
                        int interval = Integer.parseInt(intervalField.getText());

                        PlantCareInstruction instruction = new PlantCareInstruction(minMoisture, interval);
                        String idealTemp = tempField.getText();
                        String idealMoisture = moistureTextField.getText();
                        String idealLight = lightField.getText();

                        PlantSpecies species = new PlantSpecies(speciesName, instruction, idealTemp, idealMoisture, idealLight);

                        String location = locationField.getText();
                        return new Plant(name, species, location);
                    } catch (NumberFormatException e) {
                        new Alert(Alert.AlertType.ERROR, "Ungültige Eingabe").showAndWait();
                    }
                }
                return null;
            }
        });
    }
}