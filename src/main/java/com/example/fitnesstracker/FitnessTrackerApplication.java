package com.example.fitnesstracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.fitnesstracker.client")
public class FitnessTrackerApplication {
    public static void main(String[] args){
        SpringApplication.run(FitnessTrackerApplication.class, args);
    }
}
