package com.launchpath;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LaunchPathApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaunchPathApplication.class, args);
    }
}
