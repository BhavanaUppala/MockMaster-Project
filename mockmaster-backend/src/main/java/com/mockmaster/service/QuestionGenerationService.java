package com.mockmaster.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmaster.dto.AddQuestionRequest;
import com.mockmaster.dto.QuestionResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for generating quiz questions using AI (Gemini) and saving them.
 * 
 * WARNING: API Key and Rate Limits
 * - This service uses GeminiService which requires a valid API key
 * - Rate limits apply: Free tier ~15 RPM, paid tiers vary
 * - Consider implementing request throttling for production use
 * - Monitor API usage to avoid unexpected costs
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class QuestionGenerationService {

    private final GeminiService geminiService;
    private final QuizService quizService;
    private final ObjectMapper objectMapper;

    /**
     * Generates questions using Gemini AI and saves them to the specified quiz.
     * 
     * WARNING: This method makes external API calls to Gemini.
     * - Each call counts against your API quota/rate limits
     * - Large count values may result in rate limit errors
     * - Consider batching or queuing for high-volume scenarios
     * 
     * @param quizId The ID of the quiz to add questions to
     * @param topic The topic/subject for question generation (e.g., "Java Programming", "World History"). 
     *              If null, will use "general knowledge" as default.
     * @param count The number of questions to generate (recommended: 1-10 per call to avoid rate limits)
     * @return List of generated and saved QuestionResponse objects
     * @throws RuntimeException If quiz not found, API call fails, or JSON parsing fails
     */
    public List<QuestionResponse> generateAndSave(Long quizId, String topic, Integer count) {
        if (count == null || count <= 0) {
            throw new IllegalArgumentException("Count must be greater than 0");
        }
        if (count > 20) {
            log.warn("Generating {} questions in a single call may exceed rate limits. Consider batching.", count);
        }

        // Use default topic if not provided
        String effectiveTopic = (topic != null && !topic.trim().isEmpty()) 
                ? topic 
                : "general knowledge";

        // Craft prompt asking for JSON array format
        String prompt = buildPrompt(effectiveTopic, count);

        try {
            log.info("Generating {} questions for quiz {} on topic: {}", count, quizId, effectiveTopic);
            
            // Call Gemini API
            String geminiResponse = geminiService.generate(prompt);
            
            // Parse the JSON response
            List<AddQuestionRequest> questionRequests = parseGeminiResponse(geminiResponse);
            
            if (questionRequests.isEmpty()) {
                throw new RuntimeException("No questions were generated from Gemini response");
            }

            log.info("Successfully parsed {} questions from Gemini response", questionRequests.size());

            // Save each question via QuizService
            List<QuestionResponse> savedQuestions = new ArrayList<>();
            for (AddQuestionRequest request : questionRequests) {
                // Set quizId for each request
                request.setQuizId(quizId);
                
                // Save via QuizService
                QuestionResponse saved = quizService.addQuestion(request);
                savedQuestions.add(saved);
            }

            log.info("Successfully saved {} questions to quiz {}", savedQuestions.size(), quizId);
            return savedQuestions;

        } catch (Exception e) {
            log.error("Failed to generate questions for quiz {}: {}", quizId, e.getMessage(), e);
            throw new RuntimeException("Failed to generate and save questions: " + e.getMessage(), e);
        }
    }

    /**
     * Builds the prompt for Gemini API to generate questions in JSON format.
     * 
     * @param topic The topic for question generation
     * @param count Number of questions to generate
     * @return Formatted prompt string
     */
    private String buildPrompt(String topic, Integer count) {
        return String.format(
            "Generate exactly %d multiple choice questions about '%s'. " +
            "Return ONLY a valid JSON array, no other text. " +
            "Each question object must have exactly these fields: " +
            "{\"text\": \"question text here\", \"options\": [\"option A\", \"option B\", \"option C\", \"option D\"], \"correctAnswer\": \"option A\"}. " +
            "The correctAnswer must match exactly one of the options in the options array. " +
            "Format: [{\"text\":\"...\",\"options\":[\"...\",\"...\",\"...\",\"...\"],\"correctAnswer\":\"...\"}, ...]",
            count, topic
        );
    }

    /**
     * Parses the Gemini API response to extract question data.
     * 
     * @param geminiResponse Raw JSON response from Gemini API
     * @return List of AddQuestionRequest objects ready to be saved
     * @throws RuntimeException If JSON parsing fails or response format is invalid
     */
    private List<AddQuestionRequest> parseGeminiResponse(String geminiResponse) throws Exception {
        List<AddQuestionRequest> questions = new ArrayList<>();

        try {
            // Parse the Gemini response structure
            JsonNode rootNode = objectMapper.readTree(geminiResponse);
            
            // Navigate through Gemini response structure: candidates[0].content.parts[0].text
            JsonNode candidates = rootNode.path("candidates");
            if (!candidates.isArray() || candidates.size() == 0) {
                throw new RuntimeException("No candidates in Gemini response");
            }

            JsonNode content = candidates.get(0).path("content");
            JsonNode parts = content.path("parts");
            if (!parts.isArray() || parts.size() == 0) {
                throw new RuntimeException("No parts in Gemini response content");
            }

            String textContent = parts.get(0).path("text").asText();
            if (textContent == null || textContent.trim().isEmpty()) {
                throw new RuntimeException("Empty text content in Gemini response");
            }

            // Extract JSON array from the text (Gemini may wrap it in markdown or other text)
            String jsonArray = extractJsonArray(textContent);
            
            // Parse the questions array
            JsonNode questionsArray = objectMapper.readTree(jsonArray);
            if (!questionsArray.isArray()) {
                throw new RuntimeException("Expected JSON array but got: " + questionsArray.getNodeType());
            }

            // Convert each question node to AddQuestionRequest
            for (JsonNode questionNode : questionsArray) {
                AddQuestionRequest request = new AddQuestionRequest();
                
                // Extract text
                String text = questionNode.path("text").asText();
                if (text == null || text.trim().isEmpty()) {
                    log.warn("Skipping question with empty text");
                    continue;
                }
                request.setText(text);

                // Extract options array and convert to string format
                JsonNode optionsNode = questionNode.path("options");
                if (optionsNode.isArray()) {
                    List<String> optionsList = new ArrayList<>();
                    for (JsonNode option : optionsNode) {
                        optionsList.add(option.asText());
                    }
                    // Format as "A) option1\nB) option2\nC) option3\nD) option4"
                    StringBuilder optionsBuilder = new StringBuilder();
                    char label = 'A';
                    for (String option : optionsList) {
                        if (optionsBuilder.length() > 0) {
                            optionsBuilder.append("\n");
                        }
                        optionsBuilder.append(label++).append(") ").append(option);
                    }
                    request.setOptions(optionsBuilder.toString());
                } else {
                    // Fallback: use options as string if not an array
                    request.setOptions(optionsNode.asText());
                }

                // Extract correct answer
                String correctAnswer = questionNode.path("correctAnswer").asText();
                if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
                    log.warn("Skipping question with empty correctAnswer");
                    continue;
                }
                request.setCorrectAnswer(correctAnswer);

                questions.add(request);
            }

        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini response JSON: {}", e.getMessage());
            throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            // Re-throw RuntimeExceptions (e.g., from extractJsonArray or validation)
            throw e;
        }

        return questions;
    }

    /**
     * Extracts JSON array from text that may contain markdown or other formatting.
     * 
     * @param text Text that may contain a JSON array
     * @return Extracted JSON array string
     */
    private String extractJsonArray(String text) {
        // Look for JSON array boundaries
        int jsonStart = text.indexOf('[');
        int jsonEnd = text.lastIndexOf(']') + 1;
        
        if (jsonStart < 0 || jsonEnd <= jsonStart) {
            throw new RuntimeException("Could not find JSON array in response text");
        }
        
        return text.substring(jsonStart, jsonEnd);
    }
}

