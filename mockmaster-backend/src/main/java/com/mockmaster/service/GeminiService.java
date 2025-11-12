package com.mockmaster.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for interacting with Google Gemini API.
 * 
 * WARNING: API Key Security
 * - The API key is read from application.properties (gemini.api.key)
 * - For production, use environment variables instead of hardcoding in properties
 * - Never commit API keys to version control
 * - Consider using Spring Cloud Config or secrets management for production
 * 
 * WARNING: Rate Limits
 * - Google Gemini API has rate limits based on your subscription tier
 * - Free tier: ~15 requests per minute (RPM)
 * - Paid tiers: Higher limits (check current documentation)
 * - This service does NOT implement rate limiting - consider adding:
 *   - Request throttling/queuing
 *   - Exponential backoff for retries
 *   - Rate limit monitoring
 * - Excessive requests may result in API errors or account restrictions
 */
@Service
public class GeminiService {
    
    /**
     * API key for Google Gemini API.
     * Read from application.properties: gemini.api.key
     * Can be overridden via environment variable: GEMINI_API_KEY
     */
    @Value("${gemini.api.key}")
    private String geminiKey;

    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp:generateContent";

    /**
     * Generates content using Google Gemini API.
     * 
     * @param prompt The text prompt to send to Gemini
     * @return Raw JSON response from Gemini API
     * @throws Exception If the API call fails or returns an error status
     */
    public String generate(String prompt) throws Exception {
        if (geminiKey == null || geminiKey.trim().isEmpty()) {
            throw new IllegalStateException("Gemini API key is not configured. Set gemini.api.key in application.properties or GEMINI_API_KEY environment variable.");
        }

        HttpClient client = HttpClient.newHttpClient();
        String body = "{\"contents\": [{\"parts\": [{\"text\": \"" + escapeJson(prompt) + "\"}]}]}";

        HttpRequest req = HttpRequest.newBuilder()
            .uri(new URI(GEMINI_URL))
            .timeout(Duration.ofSeconds(30))
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", geminiKey)
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return resp.body();
        } else {
            throw new RuntimeException("Gemini API call failed with status " + resp.statusCode() + ": " + resp.body());
        }
    }

    /**
     * Escapes special JSON characters in a string.
     * 
     * @param s The string to escape
     * @return Escaped string safe for JSON embedding
     */
    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
