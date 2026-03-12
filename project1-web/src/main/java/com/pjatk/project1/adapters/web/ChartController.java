package com.pjatk.project1.adapters.web;

import com.pjatk.project1.application.port.in.queries.charts.GenerateChartsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/charts")
@RequiredArgsConstructor
public class ChartController {

    private final GenerateChartsUseCase uc;

    @GetMapping(value = "/payments-per-user.png", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] salesPerCustomer(
            @RequestParam(name = "from", required = false,defaultValue = "0") int from
    ) {
        return uc.paymentsPerUserPng(from);
    }

    @GetMapping(value = "/payments-by-month.png", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] salesByMonth(
    ) {
        return uc.paymentsByMonthPng();
    }


    @GetMapping(value = "/payments-by-type.png", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] salesByCountry() {
        return uc.paymentsByTypePng();
    }
}

