package com.hcltech.jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class JdbcQuickstart {

    private static final String SELECT_ACTIVE_EMPLOYEES_SQL = """
            SELECT e.emp_id,
                   CONCAT(e.first_name, ' ', e.last_name) AS full_name,
                   d.dept_name,
                   e.job_title,
                   e.salary,
                   e.hire_date
            FROM employees e
            INNER JOIN departments d ON e.dept_id = d.dept_id
            WHERE e.is_active = ?
              AND e.salary >= ?
            ORDER BY e.salary DESC
            """;

    public static void main(String[] args) {
        BigDecimal minSalary = (args.length > 0) ? new BigDecimal(args[0]) : new BigDecimal("80000.00");

        try (Connection conn = DbConfig.getConnection()) {
            printConnectionMetadata(conn);
            fetchAndPrintEmployees(conn, true, minSalary);
            demonstrateSqlInjectionSafety(conn);
        } catch (SQLException e) {
            System.err.printf("[SQL ERROR] State=%s | Code=%d | Message=%s%n",
                    e.getSQLState(), e.getErrorCode(), e.getMessage());
        }
    }

    private static void printConnectionMetadata(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        System.out.println("=== Connected to MySQL via JDBC ===");
        System.out.println("Database Product : " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
        System.out.println("JDBC Driver      : " + meta.getDriverName() + " " + meta.getDriverVersion());
        System.out.println("AutoCommit Mode  : " + conn.getAutoCommit() + "\n");
    }

    private static void fetchAndPrintEmployees(Connection conn, boolean activeOnly, BigDecimal minSalary)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ACTIVE_EMPLOYEES_SQL)) {
            ps.setBoolean(1, activeOnly);
            ps.setBigDecimal(2, minSalary);

            try (ResultSet rs = ps.executeQuery()) {
                String divider = "+--------+----------------------+------------------+--------------------------+--------------+------------+";
                System.out.println("Active Employees Earning >= Rs. " + minSalary + ":");
                System.out.println(divider);
                System.out.printf("| %-6s | %-20s | %-16s | %-24s | %-12s | %-10s |%n",
                        "EMP_ID", "FULL NAME", "DEPARTMENT", "JOB TITLE", "SALARY (INR)", "HIRE DATE");
                System.out.println(divider);

                int rowCount = 0;
                while (rs.next()) {
                    int empId = rs.getInt("emp_id");
                    String fullName = rs.getString("full_name");
                    String deptName = rs.getString("dept_name");
                    String jobTitle = rs.getString("job_title");
                    BigDecimal salary = rs.getBigDecimal("salary");
                    LocalDate hireDate = rs.getDate("hire_date").toLocalDate();

                    System.out.printf("| %-6d | %-20s | %-16s | %-24s | %12.2f | %-10s |%n",
                            empId, fullName, deptName, jobTitle, salary, hireDate);
                    rowCount++;
                }
                System.out.println(divider);
                System.out.println("Total rows returned: " + rowCount + "\n");
            }
        }
    }

    // Proves PreparedStatement treats malicious input strictly as a bound literal value
    private static void demonstrateSqlInjectionSafety(Connection conn) throws SQLException {
        String maliciousInput = "' OR '1'='1";
        String query = "SELECT COUNT(*) AS match_count FROM employees WHERE email = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, maliciousInput);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("SQL Injection Guard Check (input=\"" + maliciousInput + "\"): "
                            + rs.getInt("match_count") + " rows matched (0 expected).");
                }
            }
        }
    }
}