package com.mockmaster.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmaster.dto.AddQuestionRequest;
import com.mockmaster.dto.CreateQuizRequest;
import com.mockmaster.dto.GenerateQuestionsRequest;
import com.mockmaster.dto.QuestionResponse;
import com.mockmaster.dto.QuizResponse;
import com.mockmaster.model.Question;
import com.mockmaster.model.Quiz;
import com.mockmaster.model.Teacher;
import com.mockmaster.repository.QuestionRepository;
import com.mockmaster.repository.QuizRepository;
import com.mockmaster.repository.TeacherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final TeacherRepository teacherRepository;
    private final QuestionRepository questionRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public QuizResponse createQuiz(CreateQuizRequest request) {
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found with id: " + request.getTeacherId()));

        Quiz quiz = new Quiz();
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setTeacher(teacher);

        Quiz savedQuiz = quizRepository.save(quiz);
        return mapToQuizResponse(savedQuiz, false);
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> getAllQuizzes() {
        List<Quiz> quizzes = quizRepository.findAll();
        return quizzes.stream()
                .map(quiz -> mapToQuizResponse(quiz, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public QuizResponse getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));
        return mapToQuizResponse(quiz, true);
    }

    public QuestionResponse addQuestion(AddQuestionRequest request) {
        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + request.getQuizId()));

        Question question = new Question();
        question.setText(request.getText());
        question.setOptions(request.getOptions());
        question.setCorrectAnswer(request.getCorrectAnswer());
        question.setQuiz(quiz);

        Question savedQuestion = questionRepository.save(question);
        return mapToQuestionResponse(savedQuestion);
    }

    public List<QuestionResponse> generateQuestions(Long quizId, GenerateQuestionsRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + quizId));

        // Build prompt for Gemini
        String topic = request.getTopic() != null && !request.getTopic().trim().isEmpty() 
                ? request.getTopic() 
                : quiz.getTitle();
        
        String prompt = String.format(
            "Generate %d multiple choice questions about '%s'. " +
            "For each question, provide: question text, 4 options (labeled A, B, C, D), and the correct answer letter. " +
            "Return as JSON array with format: [{\"text\":\"question\",\"options\":\"A) opt1\\nB) opt2\\nC) opt3\\nD) opt4\",\"correctAnswer\":\"A\"}]",
            request.getCount(), topic
        );

        try {
            String geminiResponse = geminiService.generate(prompt);
            
            // Parse Gemini response
            JsonNode rootNode = objectMapper.readTree(geminiResponse);
            JsonNode candidates = rootNode.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    String text = parts.get(0).path("text").asText();
                    // Try to extract JSON array from the text
                    int jsonStart = text.indexOf('[');
                    int jsonEnd = text.lastIndexOf(']') + 1;
                    if (jsonStart >= 0 && jsonEnd > jsonStart) {
                        String jsonArray = text.substring(jsonStart, jsonEnd);
                        JsonNode questionsArray = objectMapper.readTree(jsonArray);
                        
                        List<QuestionResponse> responses = new java.util.ArrayList<>();
                        for (JsonNode questionNode : questionsArray) {
                            Question question = new Question();
                            question.setText(questionNode.path("text").asText());
                            question.setOptions(questionNode.path("options").asText());
                            question.setCorrectAnswer(questionNode.path("correctAnswer").asText());
                            question.setQuiz(quiz);
                            
                            Question savedQuestion = questionRepository.save(question);
                            responses.add(mapToQuestionResponse(savedQuestion));
                        }
                        return responses;
                    }
                }
            }
            throw new RuntimeException("Failed to parse questions from Gemini response");
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate questions: " + e.getMessage(), e);
        }
    }

    private QuizResponse mapToQuizResponse(Quiz quiz, boolean includeQuestions) {
        QuizResponse.QuizResponseBuilder builder = QuizResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .teacherId(quiz.getTeacher().getId())
                .teacherName(quiz.getTeacher().getName())
                .createdAt(quiz.getCreatedAt())
                .updatedAt(quiz.getUpdatedAt());

        if (includeQuestions) {
            List<QuestionResponse> questionResponses = quiz.getQuestions().stream()
                    .map(this::mapToQuestionResponse)
                    .collect(Collectors.toList());
            builder.questions(questionResponses);
            builder.questionCount(questionResponses.size());
        } else {
            builder.questionCount(quiz.getQuestions().size());
        }

        return builder.build();
    }

    private QuestionResponse mapToQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .text(question.getText())
                .options(question.getOptions())
                .quizId(question.getQuiz().getId())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }
}

