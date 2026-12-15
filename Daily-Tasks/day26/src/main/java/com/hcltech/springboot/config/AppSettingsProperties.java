package com.hcltech.springboot.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.platform")
public record AppSettingsProperties(
        @NotBlank String environmentLabel,
        @Min(1) int maxConcurrentJobs,
        @Email @NotBlank String supportEmail
) {}