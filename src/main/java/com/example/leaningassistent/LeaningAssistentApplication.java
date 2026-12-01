package com.example.leaningassistent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.example.leaningassistent.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class LeaningAssistentApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeaningAssistentApplication.class, args);
    }

}
