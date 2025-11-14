package com.mockmaster.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
            @Valid @RequestBody AttemptRequest request,
            @RequestHeader(value = "X-User-Identifier", required = false) String headerIdentifier,
            @RequestHeader(value = "X-User-Role", required = false) String headerRole) {

        // Optional: basic check to ensure the studentName matches header if role STUDENT
        if ("STUDENT".equalsIgnoreCase(headerRole) && headerIdentifier != null) {
            // if student tries to submit on behalf of someone else, reject
            if (!headerIdentifier.equalsIgnoreCase(request.getStudentName())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(null);
            }
        }

        // Set quizId from path variable
        request.setQuizId(id);
        AttemptResponse response = attemptService.submitAttempt(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /attempts?student=Alice
     * - If caller is STUDENT: they must supply X-User-Identifier header and it must match the student param.
     * - If caller is TEACHER: allowed (can pass any student or none to get all).
     * - If no student param and caller is not TEACHER -> 403.
     */
    @GetMapping("/attempts")
    public ResponseEntity<List<AttemptResponse>> getAttemptsByStudent(
            @RequestParam(required = false) String student,
            @RequestHeader(value = "X-User-Identifier", required = false) String headerIdentifier,
            @RequestHeader(value = "X-User-Role", required = false) String headerRole) {

        // If caller is STUDENT
        if ("STUDENT".equalsIgnoreCase(headerRole)) {
            // student must supply headerIdentifier
            if (headerIdentifier == null || headerIdentifier.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            // student may only request their own history
            if (student == null) {
                student = headerIdentifier;
            } else if (!headerIdentifier.equalsIgnoreCase(student)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            // fetch attempts for that student only
            List<AttemptResponse> attempts = attemptService.getAttemptsByStudentName(student);
            return ResponseEntity.ok(attempts);
        }

        // If caller is TEACHER or unspecified role
        if ("TEACHER".equalsIgnoreCase(headerRole)) {
            List<AttemptResponse> attempts;
            if (student != null && !student.trim().isEmpty()) {
                attempts = attemptService.getAttemptsByStudentName(student);
            } else {
                attempts = attemptService.getAllAttempts();
            }
            return ResponseEntity.ok(attempts);
        }

        // If no role header or unknown role: reject unless student param provided and we can enforce
        // For safety, we require role header; deny by default
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
