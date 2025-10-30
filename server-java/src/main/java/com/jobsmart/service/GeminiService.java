package com.jobsmart.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${jobsmart.gemini.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String generateJobInsights(String userSkills, String jobTitle, String jobDescription, String jobSkills) {
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;

            String prompt = String.format(
                "User skills: %s\n" +
                "Job: %s (%s)\n" +
                "Required skills: %s\n\n" +
                "Provide concise insights (max 200 words) on:\n" +
                "- Transition steps from current skills.\n" +
                "- Ease of transition.\n" +
                "- Job match suitability.\n" +
                "- Expected salary in Indian market." + "The output of this will be directly going to the website so no markdown nothing"+
                "simple writing and make sure to have only 30-40 words answer.",
                userSkills, jobTitle, jobDescription, jobSkills
            );

            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);
            requestBody.put("contents", new Object[]{Map.of("parts", new Object[]{part})});

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                return jsonNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            } else {
                return "Unable to generate insights at this time. Please try again later.";
            }

        } catch (Exception e) {
            return "Unable to generate insights at this time. Please try again later.";
        }
    }
}
