# Day 25: JDBC Foundations (`JdbcQuickstart`)

---

## Overview

This Maven project (`com.hcltech.jdbc`) establishes direct database connectivity from Java 21 to MySQL 8.0+ using standard JDBC (`DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`) and `mysql-connector-j`. Credentials are externalized in `src/main/resources/db.properties` with environment-variable fallback support.

---

## Key Concepts Covered

- **Externalized Credentials (`db.properties`):** Keeps JDBC URL, username, and password out of Java source code (`DbConfig.java`), with `db.properties.example` committed as a safe template.
- **Automatic Resource Management (`try-with-resources`):** Guarantees `ResultSet`, `PreparedStatement`, and `Connection` close in reverse order even when `SQLException` occurs.
- **Parameterized Queries & SQL Injection Prevention:** Binds filter parameters via `PreparedStatement.setBigDecimal(...)` and `setString(...)` rather than string concatenation.
- **Type-Safe Column Mapping:** Maps `DECIMAL` columns to `java.math.BigDecimal` and `DATE` columns to `java.time.LocalDate`.

---

## Project Structure

```text
day25-jdbc-foundations/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/hcltech/jdbc/
        │       ├── DbConfig.java
        │       └── JdbcQuickstart.java
        └── resources/
            ├── db.properties.example
            └── db.properties          (git-ignored)