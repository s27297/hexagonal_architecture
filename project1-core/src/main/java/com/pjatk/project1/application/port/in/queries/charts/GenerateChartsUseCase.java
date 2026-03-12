package com.pjatk.project1.application.port.in.queries.charts;

import java.time.YearMonth;

public interface GenerateChartsUseCase {
    byte[] paymentsPerUserPng(int startFrom);                                        // Bar
    byte[] paymentsByMonthPng(); // Line
    byte[] paymentsByTypePng();                                          // Pie
}

