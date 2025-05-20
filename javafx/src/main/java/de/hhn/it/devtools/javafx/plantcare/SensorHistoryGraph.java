package de.hhn.it.devtools.javafx.plantcare;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import de.hhn.it.devtools.apis.plantcare.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class SensorHistoryGraph extends LineChart<Number, Number> {

    private final XYChart.Series<Number, Number> series = new XYChart.Series<>();

    public SensorHistoryGraph() {
        super(new NumberAxis(), new NumberAxis());
        setTitle("Feuchtigkeitsverlauf");
        setLegendVisible(false);
        getData().add(series);
    }

    public void updateData(List<SensorData> history) {
        series.getData().clear();
        int i = 0;
        for (SensorData data : history) {
            series.getData().add(new XYChart.Data<>(i++, data.getValue()));
        }
    }
}