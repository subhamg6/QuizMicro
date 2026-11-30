package com.subham.question_service.controller;

import com.subham.question_service.model.Question;
import com.subham.question_service.model.QuestionWrapper;
import com.subham.question_service.model.Response;
import com.subham.question_service.service.QuestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/question")
public class QuestionController {
    private final QuestionService questionService;
    public QuestionController(QuestionService questionService) { this.questionService = questionService; }

    @GetMapping("/allQuestions")
    public ResponseEntity<List<Question>> getAllQuestions() { return ResponseEntity.ok(questionService.getAllQuestions()); }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() { return ResponseEntity.ok(questionService.getCategories()); }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(questionService.getQuestionsByCategory(category));
    }

    @PostMapping("/addQuestion")
    public ResponseEntity<Question> addQuestion(@RequestBody Question question) {
        return ResponseEntity.status(201).body(questionService.addQuestion(question));
    }

    @PostMapping("/addQuestions")
    public ResponseEntity<List<Question>> addQuestions(@RequestBody List<Question> questions) {
        return ResponseEntity.status(201).body(questionService.addQuestions(questions));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Integer id, @RequestBody Question question) {
        return ResponseEntity.ok(questionService.updateQuestion(id, question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Integer id) {
        questionService.deleteQuestion(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/generate")
    public ResponseEntity<List<Integer>> generate(@RequestParam String categoryName, @RequestParam Integer numQuestions) {
        return ResponseEntity.ok(questionService.getQuestionsForQuiz(categoryName, numQuestions));
    }

    @PostMapping("/getQuestions")
    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromIds(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(questionService.getQuestionsFromId(ids));
    }

    @PostMapping("/getScore")
    public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses) {
        return ResponseEntity.ok(questionService.getScore(responses));
    }
}
