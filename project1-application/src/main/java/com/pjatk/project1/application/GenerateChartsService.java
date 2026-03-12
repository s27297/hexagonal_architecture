package com.pjatk.project1.application;

import com.pjatk.project1.application.port.in.queries.charts.GenerateChartsUseCase;
import com.pjatk.project1.application.port.out.ChartGeneratorPort;
import com.pjatk.project1.application.port.out.UsersChartPort;
import lombok.RequiredArgsConstructor;

import java.time.YearMonth;
import java.util.ArrayList;

@RequiredArgsConstructor
public class GenerateChartsService implements GenerateChartsUseCase {

//    private final SalesReportQueryPort reportPort;
    private final UsersChartPort reportPort;
    private final ChartGeneratorPort chartPort;

    @Override
    public byte[] paymentsPerUserPng(int startFrom) {
        var data = reportPort.sumPaymentsPerUser(startFrom); // email/full name -> total
        var cats = new ArrayList<>(data.keySet());
        var vals = data.values().stream().toList();
        return chartPort.generateBarChart(
                "Suma payments per user",
                "user",
                "Suma wplat",
                "payments",
                cats, vals
        );
    }

    @Override
    public byte[] paymentsByMonthPng() {
        var data = reportPort.sumPaymentsByMonth(); // YearMonth -> total
        System.out.println(data);
        var labels = data.keySet().stream().map(YearMonth::toString).toList();
        System.out.println(labels);
        var vals = data.values().stream().toList();
        return chartPort.generateLineChart(
               "Sprzedaż miesięczna (globalnie)",
                "Miesiąc, start by "+labels.getFirst(),
                "Payments sum",
                "Payments",
                labels, vals
        );
    }

    @Override
    public byte[] paymentsByTypePng() {
        var data = reportPort.sumPaymentsByType();
        return chartPort.generatePieChart("Udział sprzedaży wg kraju", data);
    }
}

