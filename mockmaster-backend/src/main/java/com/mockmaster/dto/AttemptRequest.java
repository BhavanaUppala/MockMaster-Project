package com.mockmaster.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttemptRequest {

    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @NotBlank(message = "Student name is required")
    @Size(min = 1, max = 100, message = "Student name must be between 1 and 100 characters")
    private String studentName;

    @NotEmpty(message = "Answers list cannot be empty")
    @Valid
    private List<Answer> answers;
}

