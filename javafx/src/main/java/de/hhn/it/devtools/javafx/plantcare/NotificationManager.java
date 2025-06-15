package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.components.plantcare.PlantConditionEvaluator;
import javafx.scene.control.Label;
import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.PlantConditionEvaluator.ConditionLevel;

public class NotificationManager {
    private final Label notificationLabel;
    private final PlantConditionEvaluator evaluator = new PlantConditionEvaluator();

    public NotificationManager(Label notificationLabel) {
        this.notificationLabel = notificationLabel;
    }

    public void updateNotification(Plant plant) {
        ConditionLevel level = evaluator.evaluateMoistureLevel(plant);

        switch (level) {
            case GREEN -> notificationLabel.setText("✅ Pflanze ist zufrieden.");
            case YELLOW -> notificationLabel.setText("⚠️ Bald gießen – etwas trocken.");
            case RED -> notificationLabel.setText("❗ Achtung! Pflanze ist sehr trocken!");
        }
    }
}