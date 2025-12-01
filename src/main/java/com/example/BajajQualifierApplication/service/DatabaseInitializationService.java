package com.example.BajajQualifierApplication.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DatabaseInitializationService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void initializeDatabase() {
        try {
            // Create DEPARTMENT table
            jdbcTemplate.execute("DROP TABLE IF EXISTS PAYMENTS");
            jdbcTemplate.execute("DROP TABLE IF EXISTS EMPLOYEE");
            jdbcTemplate.execute("DROP TABLE IF EXISTS DEPARTMENT");

            jdbcTemplate.execute(
                "CREATE TABLE DEPARTMENT (" +
                "DEPARTMENT_ID INT PRIMARY KEY," +
                "DEPARTMENT_NAME VARCHAR(50))"
            );

            // Create EMPLOYEE table
            jdbcTemplate.execute(
                "CREATE TABLE EMPLOYEE (" +
                "EMP_ID INT PRIMARY KEY," +
                "FIRST_NAME VARCHAR(50)," +
                "LAST_NAME VARCHAR(50)," +
                "DOB DATE," +
                "GENDER VARCHAR(10)," +
                "DEPARTMENT INT," +
                "FOREIGN KEY (DEPARTMENT) REFERENCES DEPARTMENT(DEPARTMENT_ID))"
            );

            // Create PAYMENTS table
            jdbcTemplate.execute(
                "CREATE TABLE PAYMENTS (" +
                "PAYMENT_ID INT PRIMARY KEY," +
                "EMP_ID INT," +
                "AMOUNT DECIMAL(10,2)," +
                "PAYMENT_TIME TIMESTAMP," +
                "FOREIGN KEY (EMP_ID) REFERENCES EMPLOYEE(EMP_ID))"
            );

            // Insert DEPARTMENT data
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 1, "HR");
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 2, "Finance");
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 3, "Engineering");
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 4, "Sales");
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 5, "Marketing");
            jdbcTemplate.update("INSERT INTO DEPARTMENT VALUES (?, ?)", 6, "IT");

            // Insert EMPLOYEE data
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 1, "John", "Williams", "1980-05-15", "Male", 3);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 2, "Sarah", "Johnson", "1990-07-20", "Female", 2);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 3, "Michael", "Smith", "1985-02-10", "Male", 3);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 4, "Emily", "Brown", "1992-11-30", "Female", 4);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 5, "David", "Jones", "1988-09-05", "Male", 5);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 6, "Olivia", "Davis", "1995-04-12", "Female", 1);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 7, "James", "Wilson", "1983-03-25", "Male", 6);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 8, "Sophia", "Anderson", "1991-08-17", "Female", 4);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 9, "Liam", "Miller", "1979-12-01", "Male", 1);
            jdbcTemplate.update("INSERT INTO EMPLOYEE VALUES (?, ?, ?, ?, ?, ?)", 10, "Emma", "Taylor", "1993-06-28", "Female", 5);

            // Insert PAYMENTS data
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 1, 2, 65784.00, "2025-01-01 13:44:12.824");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 2, 4, 62736.00, "2025-01-06 18:36:37.892");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 3, 1, 69437.00, "2025-01-01 10:19:21.563");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 4, 3, 67183.00, "2025-01-02 17:21:57.341");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 5, 2, 66273.00, "2025-02-01 11:49:15.764");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 6, 5, 71475.00, "2025-01-01 07:24:14.453");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 7, 1, 70837.00, "2025-02-03 19:11:31.553");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 8, 6, 69628.00, "2025-01-02 10:41:15.113");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 9, 4, 71876.00, "2025-02-01 12:16:47.807");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 10, 3, 70098.00, "2025-02-03 10:11:17.341");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 11, 6, 67827.00, "2025-02-02 19:21:27.753");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 12, 5, 69871.00, "2025-02-05 17:54:17.453");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 13, 2, 72984.00, "2025-03-05 09:37:35.974");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 14, 1, 67982.00, "2025-03-01 06:09:51.983");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 15, 6, 70198.00, "2025-03-02 10:34:35.753");
            jdbcTemplate.update("INSERT INTO PAYMENTS VALUES (?, ?, ?, ?)", 16, 4, 74998.00, "2025-03-02 09:27:26.162");

        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    public String generateSQLQuery() {
        return "SELECT " +
                "d.DEPARTMENT_NAME, " +
                "ROUND(AVG(CAST(YEAR(CURRENT_DATE) - YEAR(e.DOB) AS FLOAT)), 2) AS AVERAGE_AGE, " +
                "STRING_AGG(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME), ', ') WITHIN GROUP (ORDER BY e.EMP_ID) AS EMPLOYEE_LIST " +
                "FROM DEPARTMENT d " +
                "LEFT JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
                "WHERE e.EMP_ID IN (" +
                "  SELECT DISTINCT e2.EMP_ID " +
                "  FROM EMPLOYEE e2 " +
                "  JOIN PAYMENTS p ON e2.EMP_ID = p.EMP_ID " +
                "  WHERE p.AMOUNT > 70000" +
                ") " +
                "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
                "ORDER BY d.DEPARTMENT_ID DESC";
    }
}
