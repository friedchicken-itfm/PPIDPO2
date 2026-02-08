package com.example.tests;

import com.example.provider.ProviderApplication;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

// Запускаем приложение Provider на случайном порту для теста
@SpringBootTest(classes = ProviderApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SystemIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
    }

    @Test
    public void testCurrencyProviderReturnsCorrectStructure() {
        given()
            .when()
                .get("/api/rate")
            .then()
                .statusCode(200) // Ожидаем код 200 OK
                .body("currency", equalTo("USDRUB")) // Валюта должна быть USDRUB
                .body("rate", notNullValue()) // Курс не должен быть null
                .body("rate", greaterThan(0.0f)); // Курс должен быть положительным
    }
}