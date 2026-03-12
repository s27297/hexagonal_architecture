package com.pjatk.project1.application.port.out;

import java.util.List;
import java.util.Map;

public interface ChartGeneratorPort {
    byte[] generateBarChart(String title, String xAxis, String yAxis,
                            String seriesName, List<String> categories, List<Number> values);

    byte[] generateLineChart(String title, String xAxis, String yAxis,
                             String seriesName, List<String> xLabels, List<Number> values);

    byte[] generatePieChart(String title, Map<String, Number> slices);
}

