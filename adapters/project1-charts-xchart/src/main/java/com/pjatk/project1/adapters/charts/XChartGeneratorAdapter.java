package com.pjatk.project1.adapters.charts;

import com.pjatk.project1.application.port.out.ChartGeneratorPort;
import org.knowm.xchart.*;
import org.knowm.xchart.internal.chartpart.Chart;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Component
public class XChartGeneratorAdapter implements ChartGeneratorPort {

    @Override
    public byte[] generateBarChart(String title, String xAxis, String yAxis,
                                   String seriesName, List<String> categories, List<Number> values) {
        var chart = new CategoryChartBuilder()
                .width(1300).height(550)
                .title(title).xAxisTitle(xAxis).yAxisTitle(yAxis)
                .build();
        chart.addSeries(seriesName, categories.stream().limit(10).toList(), values.stream().limit(10).toList());
        return png(chart);
    }

    @Override
    public byte[] generateLineChart(String title, String xAxis, String yAxis,
                                    String seriesName, List<String> xLabels, List<Number> values) {
        var chart = new XYChartBuilder()
                .width(900).height(550)
                .title(title).xAxisTitle(xAxis).yAxisTitle(yAxis)
                .build();
        // wykres liniowy z kategoriami na osi X – w XChart najprościej potraktować jako indexy + custom labels:
        var x = new java.util.ArrayList<Number>();
        for (int i = 0; i < xLabels.size(); i++) x.add(i);
        chart.addSeries(seriesName, x, values);
        return png(chart);
    }

    @Override
    public byte[] generatePieChart(String title, Map<String, Number> slices) {
        System.out.println(slices.toString());
        var chart = new PieChartBuilder().width(900).height(550).title(title).build();
        slices.forEach((k, v) -> chart.addSeries(k, v));
        return png(chart);
    }


    private static byte[] png(Chart chart) {
        try (var baos = new ByteArrayOutputStream()) {
            BitmapEncoder.saveBitmap(chart, baos, BitmapEncoder.BitmapFormat.PNG);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Chart render failed", e);
        }
    }
}

