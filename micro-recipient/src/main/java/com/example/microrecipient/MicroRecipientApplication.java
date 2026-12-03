package com.example.microrecipient;

import org.springframework.amqp.core.Queue;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MicroRecipientApplication {
    public static void main(String[] args) {
        SpringApplication.run(MicroRecipientApplication.class, args);
    }

    @Bean
    Queue notificationsQueue() {
        return new Queue("notifications", true);
    }
}
