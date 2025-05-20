// Datei: PlantOverview.java
package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class PlantOverview {
    private final VBox root = new VBox(10);
    private final TilePane plantGrid = new TilePane();

    public PlantOverview() {
        root.setPadding(new Insets(20));
        root.getChildren().add(new Text("MY PLANTS"));

        plantGrid.setHgap(15);
        plantGrid.setVgap(15);
        root.getChildren().add(new ScrollPane(plantGrid));

        Button addButton = new Button("+ Add Plant");
        addButton.setOnAction(e -> SceneNavigator.switchScene(new AddPlantForm().getScene()));
        root.getChildren().add(addButton);

        // Alle gespeicherten Pflanzen anzeigen
        for (Plant plant : PlantManagerSingleton.getInstance().getAllPlants()) {
            addPlantCard(plant);
        }
    }

    public Scene getScene() {
        return new Scene(root, 800, 600);
    }

    private void addPlantCard(Plant plant) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f8f8f8;");

        ImageView image = new ImageView(new Image("https://via.placeholder.com/150"));
        image.setFitHeight(100);
        image.setFitWidth(150);
        card.getChildren().addAll(image, new Text(plant.getName()), new Text("Standort: Fensterbank"));

        Button openButton = new Button("Open");
        openButton.setOnAction(e -> {
            PlantDetailView detailView = new PlantDetailView(plant);
            SceneNavigator.switchScene(detailView.getScene());
        });
        card.getChildren().add(openButton);

        plantGrid.getChildren().add(card);
    }
}