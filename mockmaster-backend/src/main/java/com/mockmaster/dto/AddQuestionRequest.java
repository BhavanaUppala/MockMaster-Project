package com.mockmaster.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddQuestionRequest {

    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @NotBlank(message = "Question text is required")
    @Size(min = 1, max = 2000, message = "Question text must be between 1 and 2000 characters")
    private String text;

    @Size(max = 2000, message = "Options must not exceed 2000 characters")
    private String options;

    @NotBlank(message = "Correct answer is required")
    @Size(max = 500, message = "Correct answer must not exceed 500 characters")
    private String correctAnswer;
}

