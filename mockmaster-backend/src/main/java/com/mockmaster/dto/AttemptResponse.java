package com.mockmaster.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptResponse {

    private Long id;
    private Long quizId;
    private String quizTitle;
    private String studentName;
    private Double score;
    private Integer totalQuestions;
    private String answers; // JSON string
    private List<QuestionAttemptDetail> questionDetails; // Per-question details
    private LocalDateTime createdAt;
}

