package com.example.tests;

import com.example.provider.ProviderApplication;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(
    classes = ProviderApplication.class, 
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"spring.cloud.zookeeper.enabled=false"}
)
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
                .statusCode(200)
                .body("currency", equalTo("USDRUB"))
                .body("rate", notNullValue())
                .body("rate", greaterThan(0.0f));
    }
}