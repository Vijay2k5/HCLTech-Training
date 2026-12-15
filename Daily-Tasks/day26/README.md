# Day 26: Spring Boot Fundamentals

**Sprint:** Week 5 · Sprint 3 · Module 6  
**Git Commit:** `day-26: spring-boot-fundamentals`  
**Done When:** Application starts cleanly in both `dev` and `prod` profiles, binds 3 externalized settings via `@ConfigurationProperties`, and exposes Web + Actuator endpoints.

---

## Overview

This Maven project (`com.hcltech.springboot`) demonstrates Spring Boot 3.3 fundamentals using `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-starter-validation`, and `spring-boot-devtools`. It binds 3 typed configuration properties via `@ConfigurationProperties`, switches runtime profiles between `dev` and `prod` YAML files, and inspects auto-configuration decisions via `--debug` and `/actuator/conditions`.

---

## Key Concepts Covered

- **Spring Boot Starters & Auto-Configuration:** Uses `spring-boot-starter-web` and `spring-boot-starter-actuator`; inspects conditional bean matches (`@ConditionalOnClass`, `@ConditionalOnMissingBean`) using `--debug`.
- **Type-Safe `@ConfigurationProperties`:** Binds `app.platform.environment-label`, `app.platform.max-concurrent-jobs`, and `app.platform.support-email` onto an immutable Java `record` (`AppSettingsProperties`) with Jakarta Bean Validation.
- **Profile-Specific Configuration (`dev` vs. `prod`):** Overrides port and platform settings cleanly across `application.yml`, `application-dev.yml` (port `8080`), and `application-prod.yml` (port `8081`).
- **Constructor Dependency Injection:** Injects `AppSettingsProperties` and `Environment` via constructor parameters in `SystemInfoController`.

---

## Project Structure

```text
day26-spring-boot-fundamentals/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/hcltech/springboot/
        │       ├── SpringBootFundamentalsApplication.java
        │       ├── config/
        │       │   └── AppSettingsProperties.java
        │       └── controller/
        │           └── SystemInfoController.java
        └── resources/
            ├── application.yml
            ├── application-dev.yml
            └── application-prod.yml