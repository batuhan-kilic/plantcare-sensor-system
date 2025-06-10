package de.hhn.it.devtools.javafx.plantcare;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;
import javafx.scene.control.Label;

public class ControlInterfaceScreen {

  @FXML
  private ImageView conditionImageView;

  @FXML
  private Slider weatherSlider;

  @FXML
  private Slider timeSlider;

  @FXML
  private Label plantNameLabel;

  private PlantViewScreen plantViewScreen;

  public void setPlantViewScreen(PlantViewScreen view) {
    this.plantViewScreen = view;

    weatherSlider.valueProperty().addListener((obs, oldV, newV) -> {
      plantViewScreen.setWeatherCondition(newV.intValue());
    });
    timeSlider.valueProperty().addListener((obs, oldV, newV) -> {
      plantViewScreen.setTimeOfDay(newV.intValue());
    });
  }

  public void initialize() {
    weatherSlider.setLabelFormatter(new StringConverter<Double>() {
      private final String[] labels = {"Clouded", "Rain", "Fog", "Sun", "Wind", "Snow"};
      @Override public String toString(Double v) {
        int i = v.intValue();
        return labels[Math.max(0, Math.min(i, labels.length - 1))];
      }
      @Override public Double fromString(String s) { return 0.0; }
    });

    timeSlider.setLabelFormatter(new StringConverter<Double>() {
      private final String[] labels = {"Morning", "Afternoon", "Evening"};
      @Override public String toString(Double v) {
        int i = v.intValue();
        return labels[Math.max(0, Math.min(i, labels.length - 1))];
      }
      @Override public Double fromString(String s) { return 0.0; }
    });

    if (PlantViewScreen.getCurrentInstance() != null) {
      plantNameLabel.setText(PlantViewScreen.getCurrentInstance().getPlantName());
    } else {
      plantNameLabel.setText("No plant selected");
    }

    weatherSlider.valueProperty().addListener((obs, oldV, newV) -> {
      PlantViewScreen view = PlantViewScreen.getCurrentInstance();
      if (view != null) {
        view.setWeatherCondition(newV.intValue());
      }
    });

    timeSlider.valueProperty().addListener((obs, oldV, newV) -> {
      PlantViewScreen view = PlantViewScreen.getCurrentInstance();
      if (view != null) {
        view.setTimeOfDay(newV.intValue());
      }
    });
  }

  public Slider getWeatherSlider() {
    return weatherSlider;
  }

  public Slider getTimeSlider() {
    return timeSlider;
  }

  private void updateConditionImage() {
    // TODO: Wetter + Tageszeit kombinieren für Image
    // Beispiel: conditionImageView.setImage(new Image("/images/Rain_Morning.png"));
  }
}
