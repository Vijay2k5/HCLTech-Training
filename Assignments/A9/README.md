# Assignment 9: Logging and Monitoring — Spring Boot SLF4J & Observability

---

## Problem Statement

1. Add SLF4J logging to a Spring Boot application.
2. Choose appropriate log levels for application startup, validation failure, and service failure.
3. Include a request or correlation identifier in diagnostic logs using `MDC`.
4. Review logs and remove passwords, tokens, and unnecessary personal information (PII).
5. Prepare a basic production monitoring checklist covering availability, latency, errors, and resource use.

---

## Project Structure

```text
assignment9-logging-monitoring/
├── pom.xml                                                          # Spring Web, Validation & Actuator dependencies
├── README.md                                                        # Log levels, sanitized extract & monitoring checklist
└── src/main/
    ├── java/com/hcltech/loggingdemo/
    │   ├── LoggingDemoApplication.java                              # Startup INFO log via ApplicationReadyEvent
    │   ├── filter/
    │   │   └── CorrelationIdFilter.java                             # Reads/generates X-Correlation-Id & sets MDC
    │   ├── dto/
    │   │   └── StudentRegistrationRequest.java                      # Registration payload record
    │   ├── service/
    │   │   └── StudentRegistrationService.java                      # Sanitized WARN / ERROR / INFO logging
    │   └── controller/
    │       └── StudentLoggingController.java                        # POST /api/students/register endpoint
    └── resources/
        └── application.properties                                   # Custom MDC console pattern & Actuator config
```

---

## Log Level Strategy

| Event | Log Level | Rationale |
| :--- | :--- | :--- |
| Application startup / successful registration | `INFO` | Confirms normal lifecycle milestones and request completion without excessive verbosity. |
| Validation failure (`missing ID`, `marks > 100`) | `WARN` | Indicates recoverable client-side input errors; helps detect bad clients or probing spikes. |
| Service failure / simulated DB timeout | `ERROR` | Captures unexpected server-side failures with stack traces requiring immediate investigation. |

---

## Correlation ID Tracking (`MDC`)

`CorrelationIdFilter` executes once per request:
1. Reads the incoming `X-Correlation-Id` header or generates a random UUID if missing.
2. Stores it in SLF4J's `MDC` (`correlationId`) and echoes it in the HTTP response header.
3. Logs total request latency (`durationMs`) and HTTP status code.
4. Calls `MDC.clear()` inside a `finally` block to prevent thread-local context leaks across pooled servlet threads.

**Configured Console Pattern (`application.properties`):**
```properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [%X{correlationId:-SYSTEM}] %logger{36} - %msg%n
```

---

## How to Run & Trigger Test Logs (VS Code PowerShell)

```powershell
# Start the Spring Boot service
mvn spring-boot:run
```

In a second PowerShell terminal, trigger all three log levels:
```powershell
# 1. Valid registration (INFO)
Invoke-RestMethod -Uri "http://localhost:8080/api/students/register" -Method Post `
  -ContentType "application/json" -Headers @{"X-Correlation-Id"="req-101-ok"} `
  -Body '{"studentId":"STU-101","email":"aarav@college.edu","password":"TestPassword123","marks":88}'

# 2. Validation failure (WARN)
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/students/register" -Method Post `
      -ContentType "application/json" -Headers @{"X-Correlation-Id"="req-102-warn"} `
      -Body '{"studentId":"STU-102","email":"diya@college.edu","password":"TestPassword123","marks":145}'
} catch { $_.ErrorDetails.Message }

# 3. Simulated service failure (ERROR)
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/students/register" -Method Post `
      -ContentType "application/json" -Headers @{"X-Correlation-Id"="req-103-err"} `
      -Body '{"studentId":"FAIL-500","email":"test@college.edu","password":"TestPassword123","marks":75}'
} catch { $_.ErrorDetails.Message }
```

---

## Sample Sanitized Log Extract

```text
2026-12-29 08:55:10.112 INFO  [SYSTEM] c.h.l.LoggingDemoApplication - Application startup complete: service=student-logging-demo status=READY
2026-12-29 08:55:24.304 INFO  [req-101-ok] c.h.l.s.StudentRegistrationService - Student registered successfully: studentId=STU-101
2026-12-29 08:55:24.310 INFO  [req-101-ok] c.h.l.filter.CorrelationIdFilter - HTTP POST /api/students/register completed with status=201 durationMs=18
2026-12-29 08:55:31.045 WARN  [req-102-warn] c.h.l.s.StudentRegistrationService - Registration rejected: studentId=STU-102 reason=INVALID_MARKS
2026-12-29 08:55:31.048 INFO  [req-102-warn] c.h.l.filter.CorrelationIdFilter - HTTP POST /api/students/register completed with status=400 durationMs=6
2026-12-29 08:55:42.519 ERROR [req-103-err] c.h.l.s.StudentRegistrationService - Service failure while registering studentId=FAIL-500
java.lang.RuntimeException: Simulated database connection timeout
	at com.hcltech.loggingdemo.service.StudentRegistrationService.register(StudentRegistrationService.java:26)
2026-12-29 08:55:42.522 INFO  [req-103-err] c.h.l.filter.CorrelationIdFilter - HTTP POST /api/students/register completed with status=500 durationMs=9
```

**Sanitization Review:** Passwords (`TestPassword123`), bearer tokens, authorization headers, and personal email addresses (`aarav@college.edu`, `diya@college.edu`) are strictly excluded from every log statement. Only opaque identifiers (`studentId`, `correlationId`) and failure reasons are logged.

---

## Basic Production Monitoring Checklist

* **Availability**
  * `/actuator/health` uptime probe configured (30s interval) with alerts on non-`200` responses.
  * Database and downstream dependency readiness checks active.
* **Latency**
  * Track p50, p95, and p99 HTTP response times using `durationMs` logs / Micrometer metrics.
  * Alert when p95 latency exceeds target threshold (e.g., `> 500 ms` sustained for 5 minutes).
* **Errors**
  * Monitor HTTP `4xx` spike rate (potential bad client deployment or unauthorized probing).
  * Alert immediately on HTTP `5xx` rate exceeding `1%` or recurring `ERROR` stack traces.
* **Resource Use**
  * Track JVM heap usage, garbage collection pauses, and servlet thread pool saturation.
  * Monitor host CPU, memory, and disk utilization (alert at `> 80%` sustained).

---

## Learning Reflection

* Learned how SLF4J `MDC` correlates multiple log lines across filters and services for a single HTTP request, simplifying root-cause debugging in distributed systems.
* Practiced separating operational log levels (`INFO`, `WARN`, `ERROR`) and enforcing strict log sanitization so sensitive credentials and PII never leak into log aggregators.