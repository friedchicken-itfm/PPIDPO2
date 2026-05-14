package com.example.printer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "rate-provider") // Имя провайдеры
public class RateClientContractTest {

    //какоц ответ ожидаем
    @Pact(consumer = "rate-printer") // клиент
    public V4Pact createPact(PactDslWithProvider builder) {
        return builder
                .given("provider is running and can return a rate")
                .uponReceiving("a request for USDRUB currency rate")
                .path("/api/rate")
                .method("GET")
                .willRespondWith()
                .status(200)
                .body(new PactDslJsonBody()
                        .stringType("currency", "USDRUB") 
                        .numberType("rate", 90.5)         
                )
                .toPact(V4Pact.class);
    }

    @Test
    void testRateClientExpectations(MockServer mockServer) {
        RestTemplate restTemplate = new RestTemplate();
        String providerUrl = mockServer.getUrl() + "/api/rate";

        // реальнй запрос к мок серверу
        RateClient.CurrencyResponse response = restTemplate.getForObject(providerUrl, RateClient.CurrencyResponse.class);

        // проверка
        assertNotNull(response);
        assertEquals("USDRUB", response.currency());
    }
}