package com.mockmaster.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmaster.dto.Answer;
import com.mockmaster.dto.AttemptRequest;
import com.mockmaster.dto.AttemptResponse;
import com.mockmaster.dto.QuestionAttemptDetail;
import com.mockmaster.model.Attempt;
import com.mockmaster.model.Question;
import com.mockmaster.model.Quiz;
import com.mockmaster.repository.AttemptRepository;
import com.mockmaster.repository.QuestionRepository;
import com.mockmaster.repository.QuizRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    public AttemptResponse submitAttempt(AttemptRequest request) {
        // Fetch quiz and validate
        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + request.getQuizId()));

        // Fetch all questions for the quiz
        List<Question> questions = questionRepository.findByQuizId(request.getQuizId());
        if (questions.isEmpty()) {
            throw new RuntimeException("Quiz has no questions");
        }

        // Create a map of questionId -> Question for quick lookup
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // Process answers and compute score
        List<QuestionAttemptDetail> questionDetails = new ArrayList<>();
        double score = 0.0;
        int totalQuestions = questions.size();

        // Create a map to store answers for JSON serialization
        Map<Long, String> answersMap = new HashMap<>();

        for (Answer answer : request.getAnswers()) {
            Question question = questionMap.get(answer.getQuestionId());
            if (question == null) {
                throw new RuntimeException("Question not found with id: " + answer.getQuestionId());
            }

            String studentAnswer = answer.getAnswer();
            String correctAnswer = question.getCorrectAnswer();
            boolean isCorrect = correctAnswer.equalsIgnoreCase(studentAnswer.trim());

            if (isCorrect) {
                score += 1.0;
            }

            // Store answer in map
            answersMap.put(answer.getQuestionId(), studentAnswer);

            // Create question detail
            QuestionAttemptDetail detail = QuestionAttemptDetail.builder()
                    .questionId(question.getId())
                    .questionText(question.getText())
                    .studentAnswer(studentAnswer)
                    .correctAnswer(correctAnswer)
                    .isCorrect(isCorrect)
                    .build();

            questionDetails.add(detail);
        }

        // Serialize answers to JSON
        String answersJson;
        try {
            answersJson = objectMapper.writeValueAsString(answersMap);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize answers to JSON", e);
        }

        // Create and save Attempt entity
        Attempt attempt = new Attempt();
        attempt.setQuiz(quiz);
        attempt.setStudentName(request.getStudentName());
        attempt.setScore(score);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setAnswers(answersJson);

        Attempt savedAttempt = attemptRepository.save(attempt);

        // Build and return response
        return AttemptResponse.builder()
                .id(savedAttempt.getId())
                .quizId(quiz.getId())
                .quizTitle(quiz.getTitle())
                .studentName(savedAttempt.getStudentName())
                .score(savedAttempt.getScore())
                .totalQuestions(savedAttempt.getTotalQuestions())
                .answers(savedAttempt.getAnswers())
                .questionDetails(questionDetails)
                .createdAt(savedAttempt.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<AttemptResponse> getAttemptsByStudentName(String studentName) {
        List<Attempt> attempts = attemptRepository.findByStudentName(studentName);
        return attempts.stream()
                .map(this::mapToAttemptResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AttemptResponse> getAllAttempts() {
        List<Attempt> attempts = attemptRepository.findAll();
        return attempts.stream()
                .map(this::mapToAttemptResponse)
                .collect(Collectors.toList());
    }

    private AttemptResponse mapToAttemptResponse(Attempt attempt) {
        // Parse questionDetails from answers JSON if needed
        // For now, return basic response without questionDetails
        return AttemptResponse.builder()
                .id(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .quizTitle(attempt.getQuiz().getTitle())
                .studentName(attempt.getStudentName())
                .score(attempt.getScore())
                .totalQuestions(attempt.getTotalQuestions())
                .answers(attempt.getAnswers())
                .createdAt(attempt.getCreatedAt())
                .build();
    }
}

