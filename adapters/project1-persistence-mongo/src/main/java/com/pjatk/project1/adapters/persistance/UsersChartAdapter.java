package com.pjatk.project1.adapters.persistance;

import com.pjatk.project1.adapters.persistance.repositories.UserRepository;
import com.pjatk.project1.application.port.out.UsersChartPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class UsersChartAdapter implements UsersChartPort {
    private final UserRepository repo;
    private final MongoTemplate mongo;


    @Override
    public Map<String, Number> sumPaymentsPerUser(Integer startFrom) {
        var out = new LinkedHashMap<String, Number>();
        var out2 = new LinkedHashMap<String, Number>();
        repo.sumPaymentsPerUser().forEach(r -> out.put(r.label(), r.total()));
        if(startFrom != null) {
            if(startFrom < 0||startFrom >= out.size()) {
                startFrom = 0;
            }
            int endTo = startFrom + 10;

            if(endTo>=out.size()) {
                endTo = out.size()-1;
            }
            for (int i = startFrom; i <= endTo; i++) {
                out2.put(out.keySet().stream().toList().get(i),out.get(out.keySet().stream().toList().get(i)));
            }
            return out2;
        }
        return out;

    }

    @Override
    public Map<YearMonth, Number> sumPaymentsByMonth() {
        var out = new LinkedHashMap<YearMonth, Number>();
        repo.sumByMonth().forEach(r -> out.put(YearMonth.parse(r.ym()), r.total()));
        return out;
    }

    @Override
    public Map<String, Number> sumPaymentsByType() {
        var out = new LinkedHashMap<String, Number>();
        repo.sumPerType().forEach(r -> out.put(r.label(), r.total()));
        return out;
    }
}
