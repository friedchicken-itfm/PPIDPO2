package com.example.provider;

import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention;
import org.springframework.http.server.observation.ServerRequestObservationContext;

import java.io.IOException;

@Configuration
public class FilterAndMetricsConfig {

    private static final Logger log = LoggerFactory.getLogger(FilterAndMetricsConfig.class);

    // 1. Фильтр для логирования запросов и ответов
    @Bean
    public Filter loggingFilter() {
        return new Filter() {
            @Override
            public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
                HttpServletRequest req = (HttpServletRequest) request;
                HttpServletResponse res = (HttpServletResponse) response;

                String clientId = req.getHeader("X-Client-Id");
                log.info(">>> Входящий запрос: {} {} (Клиент: {})", req.getMethod(), req.getRequestURI(), clientId);

                chain.doFilter(request, response);

                log.info("<<< Ответ: статус {}", res.getStatus());
            }
        };
    }

    // 2. Правильное добавление тега client_id для Spring Boot 3
    @Bean
    public DefaultServerRequestObservationConvention customObservationConvention() {
        return new DefaultServerRequestObservationConvention() {
            @Override
            public KeyValues getLowCardinalityKeyValues(ServerRequestObservationContext context) {
                // Берем стандартные теги (status, uri, method и т.д.)
                KeyValues keyValues = super.getLowCardinalityKeyValues(context);
                
                // Добавляем наш кастомный тег из заголовка
                HttpServletRequest request = context.getCarrier();
                String clientId = request.getHeader("X-Client-Id");
                
                return keyValues.and(KeyValue.of("client_id", clientId != null ? clientId : "unknown"));
            }
        };
    }
}