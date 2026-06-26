package com.example.bookintelligence;

import com.example.bookintelligence.config.BookIntelligenceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(BookIntelligenceProperties.class)
public class BookIntelligenceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookIntelligenceServiceApplication.class, args);
    }
}
