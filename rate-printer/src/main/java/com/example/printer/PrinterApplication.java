package com.example.printer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableDiscoveryClient // Включаем обнаружение сервисов
public class PrinterApplication {
    public static void main(String[] args) {
        SpringApplication.run(PrinterApplication.class, args);
    }
}