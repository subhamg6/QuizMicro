package com.subham.quiz_service.controller;

import com.subham.quiz_service.model.QuestionWrapper;
import com.subham.quiz_service.model.QuizDto;
import com.subham.quiz_service.model.Response;
import com.subham.quiz_service.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/quiz")
public class QuizController {
    private final QuizService quizService;
    public QuizController(QuizService quizService) { this.quizService = quizService; }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createQuiz(@RequestBody QuizDto dto) {
        return ResponseEntity.status(201).body(quizService.createQuiz(dto));
    }
    @GetMapping("/all")
    public ResponseEntity<List<Map<String, Object>>> getAllQuizzes() { return ResponseEntity.ok(quizService.getAllQuizzes()); }
    @GetMapping("/get/{id}")
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable Integer id) {
        return ResponseEntity.ok(quizService.getQuizQuestions(id));
    }
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getQuiz(@PathVariable Integer id) { return ResponseEntity.ok(quizService.getQuiz(id)); }
    @PostMapping("/submit/{id}")
    public ResponseEntity<Map<String, Object>> submitQuiz(@PathVariable Integer id, @RequestBody List<Response> responses) {
        return ResponseEntity.ok(quizService.calculateResult(id, responses));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Integer id) {
        quizService.deleteQuiz(id); return ResponseEntity.noContent().build();
    }
}
