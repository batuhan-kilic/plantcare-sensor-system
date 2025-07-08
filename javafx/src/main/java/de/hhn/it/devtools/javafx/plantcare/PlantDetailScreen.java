package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PlantDetailScreen {

    private final VBox root;
    private final PlantCareService service;
    private final MainView mainView;

    public PlantDetailScreen(PlantCareService service, String plantName, MainView mainView) {
        this.service = service;
        this.mainView = mainView;

        root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);

        Optional<Plant> opt = service.getAllPlants().stream()
                .filter(p -> p.getName().equalsIgnoreCase(plantName))
                .findFirst();
        if (opt.isEmpty()) {
            root.getChildren().add(new Label("Plant not found."));
            return;
        }
        Plant plant = opt.get();
        PlantSpecies sp = plant.getSpecies();
        PlantCondition cur = service.getCurrentCondition(plant);

        // HEADER
        Label nameLabel = new Label(plant.getName().toUpperCase());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        Label locLabel = new Label("Location: " + plant.getLocation());
        VBox headerBox = new VBox(5, nameLabel, locLabel);
        headerBox.setAlignment(Pos.CENTER);

        // IMAGE & STATUS
        ImageView imageView = new ImageView();
        String path = plant.getImagePath();
        if (path != null && !path.isEmpty()) {
            imageView.setImage(new Image(path));
        }
        imageView.setFitWidth(200);
        imageView.setFitHeight(150);
        imageView.setPreserveRatio(true);
        if (imageView.getImage() != null) {
            Rectangle clip = new Rectangle(200, 150);
            clip.setArcWidth(10);
            clip.setArcHeight(10);
            imageView.setClip(clip);
        }
        Node imageNode = imageView.getImage() != null ? imageView : createPlaceholder();

        // STATUS INDICATORS WITH LABELS
        VBox tempIndicator = createLabeledIndicator(
                "Temperature:\n" + String.format("%.1f°C", cur.temperature()),
                createTemperatureIndicator(cur.temperature(), sp.getMinIdealTemperature(), sp.getMaxIdealTemperature())
        );
        VBox moistIndicator = createLabeledIndicator(
                "Moisture:\n" + String.format("%.1f%%", cur.moisture()),
                createIndicatorWithIdeal(cur.moisture(), sp.getIdealMoisture())
        );
        HBox statusBox = new HBox(40, imageNode, new HBox(20, tempIndicator, moistIndicator));
        statusBox.setAlignment(Pos.CENTER);

        // AUTOMATIC CARE ADVICE
        Label advice = new Label(
                String.join("\n\n", service.getCareTips(plant))
        );
        advice.setWrapText(true);
        advice.setStyle("-fx-background-color: lightgray; -fx-padding: 10;");
        advice.setMaxWidth(600);

        // IDEAL CONDITIONS
        HBox idealBox = new HBox(20,
                createInfoCard("Ideal Temperature:", sp.getMinIdealTemperature() + " - " + sp.getMaxIdealTemperature() + " °C"),
                createInfoCard("Ideal Moisture:", sp.getIdealMoisture() + "%"),
                createInfoCard("Watering Interval:", sp.getCareInstruction().getWateringIntervalDays() + " days")
        );
        idealBox.setAlignment(Pos.CENTER);
        idealBox.setPadding(new Insets(10));
        idealBox.setStyle("-fx-background-color: lightgray;");

        // CUSTOM CARE INSTRUCTIONS
        VBox careBox = new VBox(10);
        careBox.setPadding(new Insets(10));
        careBox.setStyle("-fx-background-color: lightgray;");
        Label careTitle = new Label("Care instructions for " + sp.getName() + " in " + plant.getLocation());
        careTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        TextArea careText = new TextArea(
                String.join("\n\n", service.getCustomCareInstructions(plant))
        );
        careText.setWrapText(true);
        careText.setEditable(false);
        careText.setPrefRowCount(6);
        careBox.getChildren().addAll(careTitle, careText);

        // ACTION BUTTONS
        Button editBtn = new Button("Edit Instructions");
        editBtn.setStyle("-fx-background-color: #333; -fx-text-fill: white;");
        editBtn.setOnAction(e -> openEditDialog(plant));
        Button removeBtn = new Button("Remove Plant");
        removeBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-size: 16px;");
        removeBtn.setOnAction(e -> {
            service.removePlant(plant);
            mainView.showPlantOverview();
        });
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: #888; -fx-text-fill: white;");
        backBtn.setOnAction(e -> mainView.showPlantOverview());
        HBox btnBox = new HBox(20, editBtn, removeBtn, backBtn);
        btnBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(headerBox, statusBox, advice, idealBox, careBox, btnBox);
    }

    private VBox createLabeledIndicator(String labelText, Circle indicator) {
        Label label = new Label(labelText);
        label.setFont(Font.font("System", FontWeight.NORMAL, 12));
        VBox box = new VBox(5, indicator, label);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Circle createTemperatureIndicator(double value, double idealLow, double idealHigh) {
        double tolerance = 2.0; // ±2°C tolerance
        Color color;
        if (value < idealLow - tolerance || value > idealHigh + tolerance) {
            color = Color.RED;
        } else {
            color = Color.GREEN;
        }
        Circle c = new Circle(12, color);
        c.setStroke(Color.BLACK);
        return c;
    }

    private Circle createIndicatorWithIdeal(double value, double ideal) {
        double tol = 10.0;
        Color color = (value < ideal - tol || value > ideal + tol)
                ? Color.RED
                : Color.GREEN;
        Circle c = new Circle(12, color);
        c.setStroke(Color.BLACK);
        return c;
    }

    private void openEditDialog(Plant plant) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit Care Instructions");
        dialog.setHeaderText("Care instructions for " + plant.getName());
        ButtonType okBtn = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);
        TextArea editor = new TextArea(
                String.join("\n\n", service.getCustomCareInstructions(plant))
        );
        editor.setWrapText(true);
        editor.setPrefRowCount(10);
        dialog.getDialogPane().setContent(editor);
        dialog.setResultConverter(btn -> btn == okBtn ? editor.getText() : null);
        Optional<String> res = dialog.showAndWait();
        res.ifPresent(newText -> {
            service.updateCareInstructions(plant, newText);
            mainView.showPlantDetail(plant.getName());
        });
    }

    private VBox createInfoCard(String title, String value) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: gray; -fx-padding: 10;");
        card.getChildren().addAll(new Label(title), new Label(value));
        return card;
    }

    private Rectangle createPlaceholder() {
        Rectangle placeholder = new Rectangle(200, 150, Color.LIGHTGRAY);
        placeholder.setArcWidth(10);
        placeholder.setArcHeight(10);
        return placeholder;
    }

    public VBox getView() {
        return root;
    }
}