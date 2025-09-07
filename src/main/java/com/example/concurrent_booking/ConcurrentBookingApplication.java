package com.example.concurrent_booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ConcurrentBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConcurrentBookingApplication.class, args);
    }
}