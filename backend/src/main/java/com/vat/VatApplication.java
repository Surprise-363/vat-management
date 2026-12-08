package com.vat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class VatApplication {
    public static void main(String[] args) {
        SpringApplication.run(VatApplication.class, args);
    }
}