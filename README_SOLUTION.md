# Bajaj Qualifier 1 - Spring Boot Webhook Application

This is a Spring Boot application that solves the Bajaj Finserv Health Qualifier 1 challenge.

## Overview

The application:
1. **On Startup**: Automatically sends a POST request to generate a webhook and receives an access token
2. **Database Setup**: Initializes an H2 in-memory database with department, employee, and payment data
3. **SQL Problem**: Generates an optimized SQL query that solves the given problem
4. **Submission**: Submits the SQL query solution to the webhook URL using JWT authentication

## Problem Statement

For every department, calculate the average age of individuals with salaries exceeding ₹70,000, and produce a concatenated string containing at most 10 of their names.

### Output Columns:
- **DEPARTMENT_NAME**: The name of the department
- **AVERAGE_AGE**: The average age of employees earning more than ₹70,000
- **EMPLOYEE_LIST**: Comma-separated list of up to 10 employee names (format: FIRST_NAME LAST_NAME)

### Output Order:
Results ordered by department ID in descending order

## Database Schema

### DEPARTMENT Table
```
DEPARTMENT_ID (Primary Key)
DEPARTMENT_NAME
```

### EMPLOYEE Table
```
EMP_ID (Primary Key)
FIRST_NAME
LAST_NAME
DOB (Date of Birth)
GENDER
DEPARTMENT (Foreign Key → DEPARTMENT_ID)
```

### PAYMENTS Table
```
PAYMENT_ID (Primary Key)
EMP_ID (Foreign Key → EMP_ID)
AMOUNT (Salary credited)
PAYMENT_TIME (Date and time of transaction)
```

## Generated SQL Query

The application generates an optimized SQL query that:
- Joins DEPARTMENT, EMPLOYEE, and PAYMENTS tables
- Filters employees with salaries > 70,000
- Calculates average age for each department
- Concatenates employee names (up to 10 per department)
- Orders results by department ID in descending order

## Architecture

### Key Components

1. **BajajQualifierApplication.java**
   - Main Spring Boot application class
   - Triggers webhook flow on application startup using `@EventListener(ApplicationReadyEvent.class)`

2. **WebhookService.java**
   - Orchestrates the entire webhook flow
   - Handles communication with external APIs using RestTemplate
   - Manages database initialization and SQL query generation

3. **DatabaseInitializationService.java**
   - Creates and initializes all database tables
   - Inserts test data (departments, employees, payments)
   - Generates the optimized SQL query

4. **RestTemplateConfig.java**
   - Configuration class that provides RestTemplate bean
   - Enables HTTP communication with webhook APIs

5. **DTOs**
   - `WebhookGenerationRequest`: Request to generate webhook
   - `WebhookGenerationResponse`: Response containing webhook URL and access token
   - `TestWebhookRequest`: Request to submit the SQL query

## Building the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build Command
```bash
mvn clean package -DskipTests
```

This command will:
1. Clean previous builds
2. Compile all source files
3. Package the application as a JAR file
4. Skip running tests

### Output
The executable JAR file will be created at:
```
target/bajaj-spring-app-1.0.0.jar
```

## Running the Application

### Option 1: Using Java directly
```bash
java -jar target/bajaj-spring-app-1.0.0.jar
```

### Option 2: Using Maven
```bash
mvn spring-boot:run
```

## Application Flow

1. **Startup**: Application starts and Spring Boot initialization completes
2. **Event Trigger**: `ApplicationReadyEvent` is fired
3. **Database Init**: `DatabaseInitializationService` creates tables and inserts test data
4. **Webhook Generation**: POST request sent to generate webhook and access token
5. **SQL Generation**: Optimized SQL query is generated
6. **Query Submission**: SQL query is submitted to webhook URL with JWT authentication
7. **Completion**: Process completes and logs the webhook response

## Configuration

### Default Settings (application.properties)
```properties
spring.application.name=BajajQualifierApplication
spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
server.port=8080
```

### Dependencies (pom.xml)
- Spring Boot 3.2.0
- Spring Boot Web Starter
- Spring Boot JDBC Starter
- H2 Database
- Jackson (JSON serialization)
- JWT (io.jsonwebtoken)
- Spring Boot Test Starter

## API Endpoints Used

### Webhook Generation
- **URL**: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- **Method**: POST
- **Body**:
  ```json
  {
    "name": "John Doe",
    "regNo": "REG12347",
    "email": "john@example.com"
  }
  ```
- **Response**:
  ```json
  {
    "webhook": "<webhook_url>",
    "accessToken": "<jwt_token>"
  }
  ```

### Test Webhook (Query Submission)
- **URL**: Received from webhook generation response
- **Method**: POST
- **Headers**:
  - `Authorization`: `<accessToken>`
  - `Content-Type`: `application/json`
- **Body**:
  ```json
  {
    "finalQuery": "<SQL_QUERY>"
  }
  ```

## Key Features

✅ **Automatic Execution**: No manual endpoint invocation required
✅ **In-Memory Database**: Uses H2 for testing without external dependencies
✅ **JWT Authentication**: Implements secure token-based authentication
✅ **RESTful Communication**: Uses Spring's RestTemplate for HTTP calls
✅ **Optimized SQL**: Generates efficient, standards-compliant SQL query
✅ **Comprehensive Logging**: Includes detailed console output for debugging

## Project Structure
```
src/
├── main/
│   ├── java/com/example/BajajQualifierApplication/
│   │   ├── BajajQualifierApplication.java
│   │   ├── config/
│   │   │   └── RestTemplateConfig.java
│   │   ├── dto/
│   │   │   ├── TestWebhookRequest.java
│   │   │   ├── WebhookGenerationRequest.java
│   │   │   └── WebhookGenerationResponse.java
│   │   └── service/
│   │       ├── DatabaseInitializationService.java
│   │       └── WebhookService.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/...
```

## Troubleshooting

### Build Fails
- Ensure Java 17+ is installed: `java -version`
- Ensure Maven 3.6+ is installed: `mvn -version`
- Clear Maven cache: `mvn clean`

### Application Won't Start
- Check if port 8080 is available
- Verify internet connectivity (for webhook API calls)
- Check logs for detailed error messages

### Webhook Connection Issues
- Verify the webhook generation endpoint is accessible
- Check network connectivity to `bfhldevapigw.healthrx.co.in`
- Review console logs for HTTP error details

## Files Included

- `pom.xml` - Maven configuration with dependencies
- `src/main/java/` - All source code
- `src/main/resources/application.properties` - Spring Boot configuration
- `target/bajaj-spring-app-1.0.0.jar` - Compiled executable JAR (23.7 MB)
- `README.md` - This documentation file

## License

This project is built as part of the Bajaj Finserv Health Qualifier 1 challenge.

## Contact & Support

For issues or questions regarding this implementation, refer to the challenge documentation or contact the support team.
