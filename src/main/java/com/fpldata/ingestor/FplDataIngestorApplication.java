package com.fpldata.ingestor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

@SpringBootApplication
@EnableScheduling
public class FplDataIngestorApplication {

    public static void main(String[] args) {
        SpringApplication.run(FplDataIngestorApplication.class, args);
    }

    //to get current gameweek in GameweekService
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

}
