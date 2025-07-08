package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.Set;

public class PlantOverviewScreen {

  private final VBox root;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  public PlantOverviewScreen(PlantCareService plantCareService, MainView mainView) {
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));

    Label title = new Label("MY PLANTS");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    Button addButton = new Button("Add New Plant");
    addButton.setOnAction(e -> mainView.showAddPlantForm());
    addButton.setStyle("-fx-font-size: 14px; -fx-padding: 8 12;");

    HBox header = new HBox(10, title, addButton);
    header.setAlignment(Pos.CENTER_LEFT);
    root.getChildren().add(header);

    TilePane plantGrid = new TilePane();
    plantGrid.setHgap(20);
    plantGrid.setVgap(20);
    plantGrid.setPadding(new Insets(10));
    plantGrid.setPrefColumns(3);

    ScrollPane scroll = new ScrollPane(plantGrid);
    scroll.setFitToWidth(true);
    scroll.setPannable(true);
    VBox.setVgrow(scroll, Priority.ALWAYS);
    root.getChildren().add(scroll);

    refreshPlantGrid(plantGrid);
  }

  private void refreshPlantGrid(TilePane plantGrid) {
    plantGrid.getChildren().clear();
    Set<Plant> plants = plantCareService.getPlants();

    for (Plant p : plants) {
      plantGrid.getChildren().add(createCard(p));
    }
  }

  private VBox createCard(Plant p) {
    VBox card = new VBox(8);
    card.setPadding(new Insets(10));
    card.setAlignment(Pos.TOP_CENTER);
    card.setPrefWidth(220);
    card.setStyle("""
            -fx-background-color: white;
            -fx-border-color: lightgray;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            """);

    // Placeholder for images
    Region placeholder = new Region();
    placeholder.setPrefSize(200, 140);
    placeholder.setStyle("""
            -fx-background-color: #eee;
            -fx-border-color: #ccc;
            -fx-border-radius: 4;
            -fx-background-radius: 4;
            """);
    card.getChildren().add(placeholder);

    // Name, Species and Location
    Label nameLabel    = new Label(p.getName());
    nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
    Label speciesLabel = new Label(p.getSpecies().getName());
    speciesLabel.setStyle("-fx-text-fill: #666;");
    Label locLabel     = new Label(p.getLocation());
    locLabel.setStyle("-fx-text-fill: #666;");
    card.getChildren().addAll(nameLabel, speciesLabel, locLabel);

    double moisture = p.getMoistureLevel();  // 0–100
    ProgressBar bar = new ProgressBar(moisture / 100.0);
    bar.setPrefWidth(200);
    Label barLabel = new Label("Feuchtigkeit: " + String.format("%.0f%%", moisture));
    barLabel.setStyle("-fx-font-size: 12px;");
    card.getChildren().addAll(bar, barLabel);

    card.setOnMouseClicked(evt -> mainView.showPlantDetail(p.getName()));

    return card;
  }

  public VBox getView() {
    return root;
  }
}