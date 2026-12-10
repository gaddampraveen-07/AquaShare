package com.aquashare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AquaShareApplication {

    public static void main(String[] args) {
        SpringApplication.run(AquaShareApplication.class, args);
    }
}
