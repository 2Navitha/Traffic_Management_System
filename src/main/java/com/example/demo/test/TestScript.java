package com.example.demo.test;


import org.springframework.web.client.RestTemplate;

public class TestScript {
    public static void main(String[] args) throws InterruptedException {
        RestTemplate restTemplate = new RestTemplate();
        String baseUrl = "http://localhost:8080/api";

        // Test for 30 seconds
        for (int i = 0; i < 30; i++) {
            System.out.println("Second: " + (i + 1));

            // Get current state
            String response = restTemplate.getForObject(baseUrl + "/intersections", String.class);
            System.out.println("Response: " + response);

            // Trigger update
            restTemplate.put(baseUrl + "/intersections/update", null);

            // Wait 1 second
            Thread.sleep(1000);
        }
    }
}