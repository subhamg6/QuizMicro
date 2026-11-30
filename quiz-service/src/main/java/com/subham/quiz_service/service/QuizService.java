package com.subham.quiz_service.service;

import com.subham.quiz_service.dao.QuizDao;
import com.subham.quiz_service.feign.QuizInterface;
import com.subham.quiz_service.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class QuizService {
    private final QuizDao quizDao;
    private final QuizInterface questionClient;

    public QuizService(QuizDao quizDao, QuizInterface questionClient) {
        this.quizDao = quizDao;
        this.questionClient = questionClient;
    }

    public Map<String, Object> createQuiz(QuizDto dto) {
        if (dto == null || blank(dto.getCategoryName()) || blank(dto.getTitle()) ||
                dto.getNumQuestions() == null || dto.getNumQuestions() < 1 || dto.getNumQuestions() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title, categoryName and numQuestions (1-100) are required");
        List<Integer> ids = questionClient.getQuestionsForQuiz(dto.getCategoryName(), dto.getNumQuestions());
        if (ids == null || ids.size() != dto.getNumQuestions())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough questions available for this category");
        Quiz quiz = new Quiz();
        quiz.setTitle(dto.getTitle().trim());
        quiz.setQuestionIds(ids);
        Quiz saved = quizDao.save(quiz);
        return Map.of("id", saved.getId(), "title", saved.getTitle(), "questionCount", ids.size(), "message", "Quiz created");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllQuizzes() {
        return quizDao.findAll().stream().map(q -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", q.getId());
            m.put("title", q.getTitle());
            m.put("questionCount", q.getQuestionIds() == null ? 0 : q.getQuestionIds().size());
            return m;
        }).toList();
    }

    public Map<String, Object> getQuiz(Integer id) {
        Quiz q = findQuiz(id);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", q.getId());
        m.put("title", q.getTitle());
        m.put("questionIds", q.getQuestionIds());
        m.put("questionCount", q.getQuestionIds() == null ? 0 : q.getQuestionIds().size());
        return m;
    }

    @Transactional(readOnly = true)
    public List<QuestionWrapper> getQuizQuestions(Integer id) {
        Quiz quiz = findQuiz(id);
        if (quiz.getQuestionIds() == null || quiz.getQuestionIds().isEmpty()) return List.of();
        return questionClient.getQuestionsFromId(quiz.getQuestionIds());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> calculateResult(Integer id, List<Response> responses) {
        Quiz quiz = findQuiz(id);
        if (responses == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Responses are required");
        Set<Integer> allowed = new HashSet<>(quiz.getQuestionIds());
        Set<Integer> submitted = new HashSet<>();
        for (Response r : responses) {
            if (r == null || r.getId() == null || !allowed.contains(r.getId()) || !submitted.add(r.getId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Submit each quiz question exactly once using its question ID");
        }
        if (!submitted.equals(allowed))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Submit an answer for every question");
        Integer score = questionClient.getScore(responses);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("quizId", id);
        result.put("title", quiz.getTitle());
        result.put("score", score);
        result.put("totalQuestions", allowed.size());
        result.put("percentage", allowed.isEmpty() ? 0 : Math.round(score * 1000.0 / allowed.size()) / 10.0);
        return result;
    }

    public void deleteQuiz(Integer id) {
        quizDao.delete(findQuiz(id));
    }

    private Quiz findQuiz(Integer id) {
        return quizDao.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found: " + id));
    }

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
