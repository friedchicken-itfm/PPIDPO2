package com.example.provider;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class CurrencyController {

    private static final double BASE_RATE = 90.0;

    @GetMapping("/api/rate")
    public CurrencyResponse getRate() {
        double randomFluctuation = ThreadLocalRandom.current().nextDouble(-2.0, 2.0);
        return new CurrencyResponse("USDRUB", BASE_RATE + randomFluctuation);
    }

    // Java 17 Record (краткая запись DTO)
    public record CurrencyResponse(String currency, double rate) {}
}