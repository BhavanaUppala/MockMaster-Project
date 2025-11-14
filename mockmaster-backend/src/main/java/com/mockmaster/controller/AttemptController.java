

package com.mockmaster.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mockmaster.dto.AttemptRequest;
import com.mockmaster.dto.AttemptResponse;
import com.mockmaster.service.AttemptService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttemptController {

    private final AttemptService attemptService;

    @PostMapping("/quizzes/{id}/attempt")
    public ResponseEntity<AttemptResponse> submitAttempt(
            @PathVariable Long id,
            @Valid @RequestBody AttemptRequest request) {
        // Set quizId from path variable
        request.setQuizId(id);
        AttemptResponse response = attemptService.submitAttempt(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/attempts")
    public ResponseEntity<List<AttemptResponse>> getAttemptsByStudent(
            @RequestParam(required = false) String student) {
        List<AttemptResponse> attempts;
        if (student != null && !student.trim().isEmpty()) {
            attempts = attemptService.getAttemptsByStudentName(student);
        } else {
            attempts = attemptService.getAllAttempts();
        }
        return ResponseEntity.ok(attempts);
    }
}

