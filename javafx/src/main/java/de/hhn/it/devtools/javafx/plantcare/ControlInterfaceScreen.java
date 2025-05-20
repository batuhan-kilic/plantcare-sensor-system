package de.hhn.it.devtools.javafx.plantcare;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

public class ControlInterfaceScreen {
  @FXML
  private ImageView conditionImageView;
  @FXML
  private Slider weatherSlider;
  @FXML
  private Slider timeSlider;

  public void initialize() {
    weatherSlider.setLabelFormatter(new StringConverter<Double>() {
      private final String[] labels = {"Clouded", "Rain", "Fog", "Sun", "Wind", "Snow"};

      @Override
      public String toString(Double v) {
        int i = v.intValue();
        return labels[Math.max(0, Math.min(i, labels.length - 1))];
      }

      @Override
      public Double fromString(String s) {
        return 0.0;
      }
    });

    timeSlider.setLabelFormatter(new StringConverter<Double>() {
      private final String[] labels = {"Morning", "Afternoon", "Evening"};

      @Override
      public String toString(Double v) {
        int i = v.intValue();
        return labels[Math.max(0, Math.min(i, labels.length - 1))];
      }

      @Override
      public Double fromString(String s) {
        return 0.0;
      }
    });

    weatherSlider.valueProperty().addListener((obs, oldV, newV) -> updateConditionImage());
    timeSlider.valueProperty().addListener((obs, oldV, newV) -> updateConditionImage());
  }

  public Slider getWeatherSlider() {
    return weatherSlider;
  }

  public Slider getTimeSlider() {
    return timeSlider;
  }

  private void updateConditionImage() {
    // TODO: compute the right image based on both sliders
    // String weather = weatherSlider.getLabelFormatter().toString(weatherSlider.getValue());
    // String time    = timeSlider.getLabelFormatter().toString(timeSlider.getValue());
    // TODO: then load an image resource
    // conditionImageView.setImage(new Image("/images/" + weather + "_" + time + ".png"));
  }
}
