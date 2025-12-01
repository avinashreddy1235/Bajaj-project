package com.example.bajaj_finserv_health.runner;

import com.example.bajaj_finserv_health.dto.SubmissionRequest;
import com.example.bajaj_finserv_health.dto.WebhookRequest;
import com.example.bajaj_finserv_health.dto.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class AssignmentRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentRunner.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${bajaj.api.generate-webhook-url}")
    private String generateWebhookUrl;

    @Value("${bajaj.user.name}")
    private String name;

    @Value("${bajaj.user.regNo}")
    private String regNo;

    @Value("${bajaj.user.email}")
    private String email;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting Assignment Runner...");

        // 1. Generate Webhook
        logger.info("Step 1: Generating Webhook...");
        WebhookRequest webhookRequest = new WebhookRequest(name, regNo, email);

        WebhookResponse webhookResponse = null;
        try {
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    generateWebhookUrl, webhookRequest, WebhookResponse.class);
            webhookResponse = response.getBody();
            logger.info("Received Webhook Response: {}", webhookResponse);
        } catch (Exception e) {
            logger.error("Failed to generate webhook", e);
            return;
        }

        if (webhookResponse == null || webhookResponse.getWebhook() == null) {
            logger.error("Invalid webhook response received.");
            return;
        }

        // 2. Solve SQL Problem
        logger.info("Step 2: Constructing SQL Query...");
        String sqlQuery = constructSqlQuery();
        logger.info("SQL Query: {}", sqlQuery);

        // 3. Submit Solution
        logger.info("Step 3: Submitting Solution to {}", webhookResponse.getWebhook());
        SubmissionRequest submissionRequest = new SubmissionRequest(sqlQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + webhookResponse.getAccessToken());
        headers.set("Content-Type", "application/json");

        HttpEntity<SubmissionRequest> entity = new HttpEntity<>(submissionRequest, headers);

        try {
            ResponseEntity<String> submissionResponse = restTemplate.exchange(
                    webhookResponse.getWebhook(),
                    HttpMethod.POST,
                    entity,
                    String.class);
            logger.info("Submission Response Code: {}", submissionResponse.getStatusCode());
            logger.info("Submission Response Body: {}", submissionResponse.getBody());
        } catch (Exception e) {
            logger.error("Failed to submit solution", e);
        }

        logger.info("Assignment Runner Completed.");
    }

    private String constructSqlQuery() {
        // SQL Logic:
        // 1. Filter payments where day is 1st of month.
        // 2. Sum amounts per employee.
        // 3. Rank employees by salary within department.
        // 4. Select top 1 per department.
        // 5. Output: DEPARTMENT_NAME, SALARY, EMPLOYEE_NAME, AGE.

        return "SELECT " +
                "t.DEPARTMENT_NAME, " +
                "t.SALARY, " +
                "t.EMPLOYEE_NAME, " +
                "t.AGE " +
                "FROM ( " +
                "    SELECT " +
                "        d.DEPARTMENT_NAME, " +
                "        SUM(p.AMOUNT) AS SALARY, " +
                "        CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                "        TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                "        RANK() OVER (PARTITION BY d.DEPARTMENT_ID ORDER BY SUM(p.AMOUNT) DESC) as rnk " +
                "    FROM EMPLOYEE e " +
                "    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                "    WHERE DAY(p.PAYMENT_TIME) != 1 " +
                "    GROUP BY d.DEPARTMENT_ID, e.EMP_ID, d.DEPARTMENT_NAME, e.FIRST_NAME, e.LAST_NAME, e.DOB " +
                ") t " +
                "WHERE t.rnk = 1";
    }
}
