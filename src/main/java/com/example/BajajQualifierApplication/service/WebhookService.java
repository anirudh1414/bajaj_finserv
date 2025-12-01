package com.example.BajajQualifierApplication.service;

import com.example.BajajQualifierApplication.dto.TestWebhookRequest;
import com.example.BajajQualifierApplication.dto.WebhookGenerationRequest;
import com.example.BajajQualifierApplication.dto.WebhookGenerationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DatabaseInitializationService databaseInitializationService;

    private static final String WEBHOOK_GENERATION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String TEST_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    public void executeWebhookFlow() {
        try {
            System.out.println("Starting webhook flow...");

            // Step 1: Initialize database
            databaseInitializationService.initializeDatabase();
            System.out.println("Database initialized successfully");

            // Step 2: Generate webhook
            WebhookGenerationResponse response = generateWebhook();
            if (response == null) {
                System.err.println("Failed to generate webhook");
                return;
            }

            System.out.println("Webhook generated: " + response.getWebhook());
            System.out.println("Access Token received");

            // Step 3: Generate SQL query
            String sqlQuery = databaseInitializationService.generateSQLQuery();
            System.out.println("Generated SQL Query: " + sqlQuery);

            // Step 4: Submit the query to the webhook
            submitQueryToWebhook(response.getWebhook(), response.getAccessToken(), sqlQuery);

        } catch (Exception e) {
            System.err.println("Error in webhook flow: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private WebhookGenerationResponse generateWebhook() {
        try {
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

            return response;
        } catch (Exception e) {
            System.err.println("Error generating webhook: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void submitQueryToWebhook(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            TestWebhookRequest request = new TestWebhookRequest();
            request.setFinalQuery(sqlQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            HttpEntity<TestWebhookRequest> entity = new HttpEntity<>(request, headers);

            String response = restTemplate.postForObject(webhookUrl, entity, String.class);
            System.out.println("Webhook response: " + response);

        } catch (Exception e) {
            System.err.println("Error submitting to webhook: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
