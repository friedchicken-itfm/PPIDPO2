package com.example.printer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Collections;

@Configuration
public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    @Value("${app.version:1.0.0}") // Версия по умолчанию, если не задана
    private String appVersion;

    // Логируем версию при успешном старте приложения
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationEvent() {
        log.info("=== Rate Printer успешно запущен! Версия: {} ===", appVersion);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        
        // Добавляем интерцептор для логирования и вставки заголовка X-Client-Id
        restTemplate.setInterceptors(Collections.singletonList(new ClientHttpRequestInterceptor() {
            @Override
            // ИСПРАВЛЕНО ЗДЕСЬ: метод называется intercept, а не execute
            public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
                log.info(">>> Отправка запроса: {} {}", request.getMethod(), request.getURI());
                
                // Передаем серверу информацию о том, кто делает запрос
                request.getHeaders().add("X-Client-Id", "rate-printer-client");
                
                ClientHttpResponse response = execution.execute(request, body);
                log.info("<<< Получен ответ: статус {}", response.getStatusCode());
                return response;
            }
        }));
        
        return restTemplate;
    }
}