package com.mockmaster.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mockmaster.dto.AddQuestionRequest;
import com.mockmaster.dto.CreateQuizRequest;
import com.mockmaster.dto.GenerateQuestionsRequest;
import com.mockmaster.dto.QuestionResponse;
import com.mockmaster.dto.QuizResponse;
import com.mockmaster.service.QuestionGenerationService;
import com.mockmaster.service.QuizService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final QuestionGenerationService questionGenerationService;

    @PostMapping
    public ResponseEntity<QuizResponse> createQuiz(@Valid @RequestBody CreateQuizRequest request) {
        QuizResponse response = quizService.createQuiz(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<QuizResponse>> getAllQuizzes() {
        List<QuizResponse> quizzes = quizService.getAllQuizzes();
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizResponse> getQuizById(@PathVariable Long id) {
        QuizResponse quiz = quizService.getQuizById(id);
        return ResponseEntity.ok(quiz);
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable Long id,
            @Valid @RequestBody AddQuestionRequest request) {
        // Set quizId from path variable
        request.setQuizId(id);
        QuestionResponse response = quizService.addQuestion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/generate-questions")
    public ResponseEntity<List<QuestionResponse>> generateQuestions(
            @PathVariable Long id,
            @Valid @RequestBody GenerateQuestionsRequest request) {
        String topic = request.getTopic() != null && !request.getTopic().trim().isEmpty() 
                ? request.getTopic() 
                : null;
        List<QuestionResponse> questions = questionGenerationService.generateAndSave(
                id, topic, request.getCount());
        return ResponseEntity.status(HttpStatus.CREATED).body(questions);
    }
}

