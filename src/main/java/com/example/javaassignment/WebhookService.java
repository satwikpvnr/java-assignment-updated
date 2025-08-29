package com.example.javaassignment;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Replace with your details
    private static final String NAME = "Satwik";
    private static final String REG_NO = "22BEC1226"; // Even -> Question 2
    private static final String EMAIL = "satwik@example.com";

    // SQL Solution for Question 2
    private static final String FINAL_SQL_QUERY =
        "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
        "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
        "FROM EMPLOYEE e1 " +
        "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
        "LEFT JOIN EMPLOYEE e2 " +
        "ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB " +
        "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
        "ORDER BY e1.EMP_ID DESC;";

    public void executeFlow() {
        try {
            // 1. Generate Webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            JSONObject requestBody = new JSONObject();
            requestBody.put("name", NAME);
            requestBody.put("regNo", REG_NO);
            requestBody.put("email", EMAIL);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    generateUrl, HttpMethod.POST, entity, String.class);

            JSONObject jsonResponse = new JSONObject(response.getBody());
            String webhookUrl = jsonResponse.getString("webhook");
            String accessToken = jsonResponse.getString("accessToken");

            System.out.println("Generated Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            // 2. Submit Final SQL Query
            JSONObject finalQueryJson = new JSONObject();
            finalQueryJson.put("finalQuery", FINAL_SQL_QUERY);

            HttpHeaders postHeaders = new HttpHeaders();
            postHeaders.setContentType(MediaType.APPLICATION_JSON);
            postHeaders.set("Authorization", accessToken);

            HttpEntity<String> postEntity = new HttpEntity<>(finalQueryJson.toString(), postHeaders);

            ResponseEntity<String> postResponse = restTemplate.exchange(
                    webhookUrl, HttpMethod.POST, postEntity, String.class);

            System.out.println("Submission Response: " + postResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
