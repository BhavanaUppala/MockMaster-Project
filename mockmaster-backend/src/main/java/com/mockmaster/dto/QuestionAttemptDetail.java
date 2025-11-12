package com.mockmaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionAttemptDetail {

    private Long questionId;
    private String questionText;
    private String studentAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
}

