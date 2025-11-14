package com.mockmaster.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;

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
//    @Value("${gemini.api.key}")
//    private String geminiKey;

    @Value("${GEMINI_API_KEY:${gemini.api.key:}}")
    private String geminiKey;


    @PostConstruct
    public void init() {
        System.out.println("GEMINI KEY (first 8 chars): " + (geminiKey == null ? "NULL" : geminiKey.substring(0, Math.min(8, geminiKey.length())) + "..."));
    }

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

// add imports at top of file


    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Calls generate(prompt) then extracts the text content from the Gemini response JSON.
     * Returns the textual content (concatenated parts) or throws on parse error.
     */
    public String generateText(String prompt) throws Exception {
        String raw = generate(prompt); // existing method returns full JSON body
        try {
            JsonNode root = objectMapper.readTree(raw);
            // The Google generative language response often has: candidates -> content -> parts -> text
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (JsonNode p : parts) {
                        sb.append(p.path("text").asText());
                    }
                    return sb.toString();
                }
            }
            // Some responses may have a top-level 'output' or different schema — try a fallback
            JsonNode outputText = root.findValue("text");
            if (outputText != null) return outputText.asText();
            throw new RuntimeException("Could not extract text from Gemini response");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage(), e);
        }
    }

    /**
     * Call generateText with simple retries for network or rate-limit failures.
     */
    public String generateTextWithRetry(String prompt, int tries, long initialDelayMillis) throws Exception {
        long delay = initialDelayMillis;
        for (int i = 1; i <= tries; i++) {
            try {
                return generateText(prompt);
            } catch (Exception ex) {
                // for 4xx client errors (bad prompt, auth) don't retry
                String msg = ex.getMessage() == null ? "" : ex.getMessage();
                if (msg.contains("401") || msg.contains("403") || msg.contains("400")) {
                    throw ex;
                }
                if (i == tries) throw ex;
                // backoff
                Thread.sleep(delay);
                delay = Math.min(delay * 2, TimeUnit.SECONDS.toMillis(30));
            }
        }
        throw new RuntimeException("Unhandled retry error");
    }
}