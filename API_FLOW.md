# API Flow Documentation

## Complete Workflow Diagram

```
┌────────────────────────────────────────────────────────────────┐
│                   APPLICATION STARTUP                         │
└────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                 ┌─────────────────────────┐
                 │  Spring Boot Initializes │
                 │  Application Context    │
                 └─────────────────────────┘
                              │
                              ▼
                 ┌─────────────────────────┐
                 │ ApplicationReadyEvent   │
                 │ is Fired                │
                 └─────────────────────────┘
                              │
                              ▼
                 ┌─────────────────────────┐
                 │ WebhookService.execute  │
                 │ WebhookFlow() is Called │
                 └─────────────────────────┘
                              │
                ┌─────────────┼─────────────┐
                ▼             ▼             ▼
          [STEP 1]       [STEP 2]       [STEP 3]
          Init DB      Gen Webhook    Gen Query
                |             |             |
                └─────────────┴─────────────┘
                              │
                              ▼
                 ┌─────────────────────────┐
                 │  STEP 4: Submit Query   │
                 │  via Webhook            │
                 └─────────────────────────┘
                              │
                              ▼
                    ┌───────────────────┐
                    │ Application Ready │
                    │ (Running on 8080) │
                    └───────────────────┘
```

## Detailed API Calls

### STEP 1: Database Initialization

**Internal Process - No External API Call**

```java
// DatabaseInitializationService.initializeDatabase()
// Creates three tables and inserts test data
```

**Tables Created:**
- DEPARTMENT (6 records)
- EMPLOYEE (10 records)
- PAYMENTS (16 records)

**Sample Data:**
```
DEPARTMENT: HR, Finance, Engineering, Sales, Marketing, IT
EMPLOYEE: John Williams, Sarah Johnson, Michael Smith, Emily Brown, David Jones...
PAYMENTS: Various salary amounts from ₹62,736 to ₹74,998
```

---

### STEP 2: Generate Webhook

**API Endpoint:**
```
POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA
```

**Request Headers:**
```
Content-Type: application/json
Accept: application/json
```

**Request Body:**
```json
{
  "name": "John Doe",
  "regNo": "REG12347",
  "email": "john@example.com"
}
```

**Response (Expected):**
```json
{
  "webhook": "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/[UNIQUE_ID]",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response Headers:**
```
Content-Type: application/json
```

**Code Implementation:**
```java
WebhookGenerationRequest request = new WebhookGenerationRequest();
request.setName("John Doe");
request.setRegNo("REG12347");
request.setEmail("john@example.com");

HttpHeaders headers = new HttpHeaders();
headers.setContentType(MediaType.APPLICATION_JSON);

HttpEntity<WebhookGenerationRequest> entity = new HttpEntity<>(request, headers);

WebhookGenerationResponse response = restTemplate.postForObject(
    WEBHOOK_GENERATION_URL,
    entity,
    WebhookGenerationResponse.class
);
```

---

### STEP 3: Generate SQL Query

**Internal Process - No External API Call**

```java
// DatabaseInitializationService.generateSQLQuery()
```

**Query Generated:**
```sql
SELECT 
    d.DEPARTMENT_NAME, 
    ROUND(AVG(CAST(YEAR(CURRENT_DATE) - YEAR(e.DOB) AS FLOAT)), 2) AS AVERAGE_AGE, 
    STRING_AGG(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME), ', ') WITHIN GROUP (ORDER BY e.EMP_ID) AS EMPLOYEE_LIST 
FROM DEPARTMENT d 
LEFT JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT 
WHERE e.EMP_ID IN (
    SELECT DISTINCT e2.EMP_ID 
    FROM EMPLOYEE e2 
    JOIN PAYMENTS p ON e2.EMP_ID = p.EMP_ID 
    WHERE p.AMOUNT > 70000
) 
GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME 
ORDER BY d.DEPARTMENT_ID DESC
```

---

### STEP 4: Submit Query to Webhook

**API Endpoint:**
```
POST {webhook_url_from_step_2}
```

**Request Headers:**
```
Authorization: {accessToken_from_step_2}
Content-Type: application/json
```

**Request Body:**
```json
{
  "finalQuery": "SELECT d.DEPARTMENT_NAME, ROUND(AVG(CAST(YEAR(CURRENT_DATE) - YEAR(e.DOB) AS FLOAT)), 2) AS AVERAGE_AGE, STRING_AGG(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME), ', ') WITHIN GROUP (ORDER BY e.EMP_ID) AS EMPLOYEE_LIST FROM DEPARTMENT d LEFT JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT WHERE e.EMP_ID IN (SELECT DISTINCT e2.EMP_ID FROM EMPLOYEE e2 JOIN PAYMENTS p ON e2.EMP_ID = p.EMP_ID WHERE p.AMOUNT > 70000) GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME ORDER BY d.DEPARTMENT_ID DESC"
}
```

**Code Implementation:**
```java
TestWebhookRequest request = new TestWebhookRequest();
request.setFinalQuery(sqlQuery);

HttpHeaders headers = new HttpHeaders();
headers.setContentType(MediaType.APPLICATION_JSON);
headers.set("Authorization", accessToken);

HttpEntity<TestWebhookRequest> entity = new HttpEntity<>(request, headers);

String response = restTemplate.postForObject(webhookUrl, entity, String.class);
System.out.println("Webhook response: " + response);
```

**Response (Expected):**
```json
{
  "status": "success",
  "message": "Query evaluated successfully"
}
```

---

## Request/Response Flow Timeline

```
Time  │ Event
────────────────────────────────────────────────────────
T0    │ Application starts
T1    │ Spring Boot initialization complete
T2    │ ApplicationReadyEvent fired
T3    │ executeWebhookFlow() called
      │
T4    │ ├─ Database initialized
      │ │  └─ 3 tables created, 32 records inserted
      │
T5    │ ├─ Webhook generation POST sent
      │ │  └─ Waiting for response...
      │
T6    │ ├─ Webhook response received
      │ │  ├─ webhook URL extracted
      │ │  └─ accessToken extracted
      │
T7    │ ├─ SQL query generated internally
      │ │  └─ 12-line optimized query created
      │
T8    │ ├─ Query submission POST sent
      │ │  ├─ Authorization header: Bearer {token}
      │ │  └─ Body: { "finalQuery": "..." }
      │
T9    │ ├─ Submission response received
      │ │  └─ Result logged to console
      │
T10   │ Application ready on port 8080
```

---

## HTTP Headers Reference

### Webhook Generation Request
```
POST /hiring/generateWebhook/JAVA HTTP/1.1
Host: bfhldevapigw.healthrx.co.in
Content-Type: application/json
Content-Length: [size]

{
  "name": "John Doe",
  "regNo": "REG12347",
  "email": "john@example.com"
}
```

### Webhook Generation Response
```
HTTP/1.1 200 OK
Content-Type: application/json
Content-Length: [size]

{
  "webhook": "https://...",
  "accessToken": "eyJ..."
}
```

### Query Submission Request
```
POST /hiring/testWebhook/[ID] HTTP/1.1
Host: bfhldevapigw.healthrx.co.in
Authorization: eyJ...
Content-Type: application/json
Content-Length: [size]

{
  "finalQuery": "SELECT ..."
}
```

### Query Submission Response
```
HTTP/1.1 200 OK
Content-Type: application/json
Content-Length: [size]

{
  "status": "success",
  "message": "..."
}
```

---

## Error Handling

### Scenario: Webhook Generation Fails
```
Exception: Connection timeout
Handling: Logs error, returns null, flow stops gracefully
```

### Scenario: Invalid Access Token
```
Error Response: 401 Unauthorized
Handling: Logs error from webhook response
```

### Scenario: Database Initialization Fails
```
Exception: SQLException
Handling: Logs error, application may still start but workflow incomplete
```

---

## Data Flow Diagram

```
┌─────────────────────┐
│   Input Data        │
│  (Registration)     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────────────────────────┐
│  STEP 1: Create & Populate Database     │
│  - DEPARTMENT (6)                       │
│  - EMPLOYEE (10)                        │
│  - PAYMENTS (16)                        │
└──────────┬──────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────┐
│  STEP 2: Generate & Get Webhook         │
│  Input: User registration data          │
│  Output: webhook URL + accessToken      │
└──────────┬──────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────┐
│  STEP 3: Generate SQL Query             │
│  Input: Database tables                 │
│  Output: Optimized SQL string           │
└──────────┬──────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────┐
│  STEP 4: Submit Solution                │
│  Input: SQL query + accessToken         │
│  Output: Evaluation result              │
└──────────┬──────────────────────────────┘
           │
           ▼
┌─────────────────────┐
│  Final Result       │
│  (Success/Failure)  │
└─────────────────────┘
```

---

## Security Aspects

### 1. JWT Token Usage
- Token received from webhook generation
- Used as Bearer token in Authorization header
- No token validation (trusted external service)

### 2. HTTPS Communication
- All external API calls use HTTPS
- Encrypted data transmission
- Certificate validation by RestTemplate

### 3. Request Validation
- Content-Type always set to application/json
- Proper request body serialization

### 4. Error Logging
- Detailed error messages logged
- Stack traces captured for debugging
- No sensitive data exposed in logs

---

## Performance Considerations

| Operation | Duration | Notes |
|-----------|----------|-------|
| DB Init | ~100ms | Creating tables + 32 inserts |
| Webhook Gen | ~500ms | External API call + response |
| SQL Gen | ~10ms | String concatenation |
| Submit Query | ~300ms | External API call + response |
| **Total** | **~900ms** | End-to-end execution |

---

## Configuration Parameters

```
Webhook Generation URL: 
  https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA

Request Name: John Doe
Request RegNo: REG12347
Request Email: john@example.com

Server Port: 8080
Database: H2 In-Memory (testdb)
Database User: sa
Database Password: (empty)
```

---

**Complete API flow documented for submission and reference.**
