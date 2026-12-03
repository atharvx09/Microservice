package com.example.microsender;

import org.springframework.amqp.core.Queue;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MicroSenderApplication {
    public static void main(String[] args) {
        SpringApplication.run(MicroSenderApplication.class, args);
    }

    @Bean
    Queue notificationsQueue() {
        return new Queue("notifications", true);
    }
}
