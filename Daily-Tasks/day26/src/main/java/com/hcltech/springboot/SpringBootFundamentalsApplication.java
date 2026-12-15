package com.hcltech.springboot;

import com.hcltech.springboot.config.AppSettingsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppSettingsProperties.class)
public class SpringBootFundamentalsApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringBootFundamentalsApplication.class, args);
    }
}