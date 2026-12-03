package com.example.microcollector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MicroCollectorApplication {
    public static void main(String[] args) {
        SpringApplication.run(MicroCollectorApplication.class, args);
    }
}
