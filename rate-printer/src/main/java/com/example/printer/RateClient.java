package com.example.printer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RateClient {

    private final RestTemplate restTemplate;

    @Value("${service.provider.url}")
    private String providerUrl;

    public RateClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Scheduled(fixedRate = 5000)
    public void printRate() {
        try {
            CurrencyResponse response = restTemplate.getForObject(providerUrl, CurrencyResponse.class);
            if (response != null) {
                System.out.printf("Текущий курс %s: %.2f%n", response.currency(), response.rate());
            }
        } catch (Exception e) {
            System.err.println("Ошибка подключения к сервису провайдера: " + e.getMessage());
        }
    }

    public record CurrencyResponse(String currency, double rate) {}
}