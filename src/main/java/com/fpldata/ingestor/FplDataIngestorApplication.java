package com.fpldata.ingestor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FplDataIngestorApplication {

    public static void main(String[] args) {
        SpringApplication.run(FplDataIngestorApplication.class, args);
    }

}
