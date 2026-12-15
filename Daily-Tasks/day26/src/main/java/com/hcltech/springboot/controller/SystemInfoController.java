package com.hcltech.springboot.controller;

import com.hcltech.springboot.config.AppSettingsProperties;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
public class SystemInfoController {

    private final AppSettingsProperties settings;
    private final Environment environment;

    public SystemInfoController(AppSettingsProperties settings, Environment environment) {
        this.settings = settings;
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> getActiveConfiguration() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("activeProfiles", environment.getActiveProfiles());
        response.put("serverPort", environment.getProperty("server.port", "8080"));
        response.put("environmentLabel", settings.environmentLabel());
        response.put("maxConcurrentJobs", settings.maxConcurrentJobs());
        response.put("supportEmail", settings.supportEmail());
        return response;
    }
}