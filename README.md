🚀 Bajaj Finserv Health | Qualifier 1 | JAVA
✅ Complete Spring Boot Solution — Ready for Submission
📅 Build Date: December 1, 2025
🟢 Build Status: SUCCESS
🟢 Deployment Status: READY

📌 Overview

This project is a fully automated Spring Boot application designed for the Bajaj Finserv Health – Qualifier 1 (JAVA) assessment.

The application:

✔ Automatically triggers on startup
✔ Generates a webhook via REST API
✔ Computes the required SQL solution
✔ Stores the SQL in an H2 in-memory database
✔ Submits the final SQL query to the webhook using JWT authentication
✔ Follows all requirements given in the problem statement

This repository is fully ready for submission.

Quick Start
mvn clean package -DskipTests
java -jar target/bajaj-spring-app-1.0.0.jar

On running, the application will automatically:

Initialize an H2 database

Send the generateWebhook API request

Receive the webhook URL + access token

Generate the SQL solution

Submit the solution with JWT

Print API call status in the console

✔ Executable JAR

File: target/bajaj-spring-app-1.0.0.jar

Type: Standalone executable

Status: Ready to submit

✔ Complete Source Code

7 Java classes

Clean and structured

Includes automatic startup logic

No controllers (as required)

✔ Full Documentation

8 documentation files

Complete system explanation

API flow diagrams

SQL logic explanation

Submission checklist

Build verification

🧠 Problem Statement (Summary)

For each department:

Consider employees who received any payment > ₹70,000

Calculate their average age

Generate a comma-separated list of up to 10 employee names

Format names as: FIRST_NAME LAST_NAME

Order output by department_id DESC

WITH high_paid AS (
    SELECT DISTINCT 
        e.emp_id, 
        e.first_name, 
        e.last_name, 
        e.dob, 
        e.department
    FROM employee e
    JOIN payments p 
        ON e.emp_id = p.emp_id
    WHERE p.amount > 70000
),
emp_age AS (
    SELECT 
        h.*,
        DATE_PART('year', AGE(CURRENT_DATE, h.dob))::int AS age
    FROM high_paid h
),
dept_summary AS (
    SELECT
        d.department_id,
        d.department_name,
        ROUND(AVG(a.age)::numeric, 2) AS average_age,
        (
            SELECT STRING_AGG(fname || ' ' || lname, ', ')
            FROM (
                SELECT 
                    a2.first_name AS fname,
                    a2.last_name AS lname
                FROM emp_age a2
                WHERE a2.department = d.department_id
                ORDER BY a2.emp_id
                LIMIT 10
            ) x
        ) AS employee_list
    FROM department d
    LEFT JOIN emp_age a
        ON d.department_id = a.department
    GROUP BY d.department_id, d.department_name
)
SELECT
    department_name AS DEPARTMENT_NAME,
    average_age AS AVERAGE_AGE,
    employee_list AS EMPLOYEE_LIST
FROM dept_summary
ORDER BY department_id DESC;
Application Startup
       ↓
StartupRunner (ApplicationRunner)
       ↓
Generate Webhook API Call
       ↓
Receive webhook URL + accessToken
       ↓
Generate SQL Query
       ↓
Store SQL in H2 Database
       ↓
Submit Final SQL to Webhook (JWT)
       ↓
Exit / Remain running



