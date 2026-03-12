package com.pjatk.project1.application.port.out;

import java.time.YearMonth;
import java.util.Map;

public interface UsersChartPort {
    Map<String, Number> sumPaymentsPerUser(Integer startFrom);
    Map<YearMonth, Number> sumPaymentsByMonth();
    Map<String, Number> sumPaymentsByType();

}
