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

    public AddPlantDialog() {
        setTitle("Neue Pflanze hinzufügen");
        setHeaderText("Bitte Pflanzendaten eingeben:");

        ButtonType addButtonType = new ButtonType("Hinzufügen", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        nameField = new TextField();
        speciesField = new TextField();
        minMoistureField = new TextField();
        intervalField = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Art:"), 0, 1);
        grid.add(speciesField, 1, 1);
        grid.add(new Label("Min. Feuchtigkeit:"), 0, 2);
        grid.add(minMoistureField, 1, 2);
        grid.add(new Label("Gießintervall (Tage):"), 0, 3);
        grid.add(intervalField, 1, 3);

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
                        PlantSpecies species = new PlantSpecies(speciesName, instruction);
                        return new Plant(name, species);
                    } catch (NumberFormatException e) {
                        new Alert(Alert.AlertType.ERROR, "Ungültige Eingabe").showAndWait();
                    }
                }
                return null;
            }
        });
    }
}