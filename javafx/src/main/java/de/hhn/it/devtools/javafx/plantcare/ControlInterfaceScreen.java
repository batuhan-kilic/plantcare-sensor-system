package de.hhn.it.devtools.javafx.plantcare;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;
import javafx.scene.control.Label;

/**
 * Controller for the plant care control interface screen.
 * <p>
 * Binds UI sliders for weather and time of day to a {@link PlantViewScreen},
 * updates the plant name label, and displays the corresponding condition image.
 */

public class ControlInterfaceScreen {
  /**
   * ImageView used to display the current weather/time condition icon.
   */
  @FXML
  private ImageView conditionImageView;

  /**
   * Slider to select the weather condition.
   * <p>
   * Labels: Clouded, Rain, Fog, Sun, Wind, Snow.
   * </p>
   */
  @FXML
  private Slider weatherSlider;

  /**
   * Slider to select the time of day.
   * <p>
   * Labels: Morning, Afternoon, Evening.
   * </p>
   */
  @FXML
  private Slider timeSlider;

  /**
   * Label showing the name of the currently selected plant.
   */
  @FXML
  private Label plantNameLabel;

  /**
   * Reference to the associated {@link PlantViewScreen} instance.
   */
  private PlantViewScreen plantViewScreen;


  /**
   * Sets the {@link PlantViewScreen} that this controller will update.
   * <p>
   * Adds listeners to the weather and time sliders so that changes
   * are propagated to the provided view.
   * </p>
   *
   * @param view the PlantViewScreen to bind to
   */
  public void setPlantViewScreen(PlantViewScreen view) {
    this.plantViewScreen = view;

    weatherSlider.valueProperty().addListener((obs, oldV, newV) -> {
      plantViewScreen.setWeatherCondition(newV.intValue());
    });
    timeSlider.valueProperty().addListener((obs, oldV, newV) -> {
      plantViewScreen.setTimeOfDay(newV.intValue());
    });
  }

  /**
   * Initializes the controller after the FXML fields have been injected.
   * <p>
   * Sets up label formatters for the sliders, initializes the plant name label,
   * and binds slider changes to the current {@link PlantViewScreen} instance.
   * </p>
   * <p>
   * This method is automatically called by the JavaFX runtime.
   */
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

  /**
   * Updates the condition image view based on the current slider values.
   */
  private void updateConditionImage() {
    // TODO: compute the right image based on both sliders
    // String weather = weatherSlider.getLabelFormatter().toString(weatherSlider.getValue());
    // String time    = timeSlider.getLabelFormatter().toString(timeSlider.getValue());
    // TODO: then load an image resource
    // conditionImageView.setImage(new Image("/images/" + weather + "_" + time + ".png"));
  }
}
