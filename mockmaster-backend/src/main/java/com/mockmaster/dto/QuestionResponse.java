package com.mockmaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionResponse {

    private Long id;
    private String text;
    private String options;
    // Note: correctAnswer is intentionally excluded for student view
    private Long quizId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

