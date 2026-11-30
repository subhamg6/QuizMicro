package com.subham.question_service.service;

import com.subham.question_service.dao.QuestionDao;
import com.subham.question_service.model.Question;
import com.subham.question_service.model.QuestionWrapper;
import com.subham.question_service.model.Response;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class QuestionService {
    private final QuestionDao questionDao;
    public QuestionService(QuestionDao questionDao) { this.questionDao = questionDao; }

    public List<Question> getAllQuestions() { return questionDao.findAll(); }
    public List<String> getCategories() {
        return questionDao.findAll().stream().map(Question::getCategory).filter(Objects::nonNull)
                .distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }
    public List<Question> getQuestionsByCategory(String category) { return questionDao.findByCategoryIgnoreCase(category); }

    public Question addQuestion(Question question) { validate(question); question.setId(null); return questionDao.save(question); }
    public List<Question> addQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question list cannot be empty");
        questions.forEach(this::validate); questions.forEach(q -> q.setId(null)); return questionDao.saveAll(questions);
    }
    public Question updateQuestion(Integer id, Question input) {
        validate(input);
        Question existing = questionDao.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found: " + id));
        existing.setQuestionTitle(input.getQuestionTitle()); existing.setOption1(input.getOption1());
        existing.setOption2(input.getOption2()); existing.setOption3(input.getOption3()); existing.setOption4(input.getOption4());
        existing.setRightAnswer(input.getRightAnswer()); existing.setDifficultylevel(input.getDifficultylevel()); existing.setCategory(input.getCategory());
        return questionDao.save(existing);
    }
    public void deleteQuestion(Integer id) {
        if (!questionDao.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found: " + id);
        questionDao.deleteById(id);
    }
    public List<Integer> getQuestionsForQuiz(String category, Integer count) {
        if (count == null || count < 1 || count > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "numQuestions must be between 1 and 100");
        List<Integer> ids = questionDao.findRandomQuestionsByCategory(category, count);
        if (ids.size() < count) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only " + ids.size() + " questions available in category " + category);
        return ids;
    }
    public List<QuestionWrapper> getQuestionsFromId(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question IDs cannot be empty");
        Map<Integer, Question> byId = new HashMap<>(); questionDao.findAllById(ids).forEach(q -> byId.put(q.getId(), q));
        List<QuestionWrapper> result = new ArrayList<>();
        for (Integer id : ids) {
            Question q = byId.get(id);
            if (q == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found: " + id);
            result.add(new QuestionWrapper(q.getId(), q.getQuestionTitle(), q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4()));
        }
        return result;
    }
    public int getScore(List<Response> responses) {
        if (responses == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Responses are required");
        int score = 0;
        for (Response response : responses) {
            if (response.getId() == null || response.getResponse() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each response needs question id and response");
            Question q = questionDao.findById(response.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found: " + response.getId()));
            if (q.getRightAnswer() != null && q.getRightAnswer().trim().equalsIgnoreCase(response.getResponse().trim())) score++;
        }
        return score;
    }
    private void validate(Question q) {
        if (q == null || blank(q.getQuestionTitle()) || blank(q.getOption1()) || blank(q.getOption2()) ||
            blank(q.getOption3()) || blank(q.getOption4()) || blank(q.getRightAnswer()) || blank(q.getCategory()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question title, four options, correct answer and category are required");
        List<String> options = List.of(q.getOption1().trim(), q.getOption2().trim(), q.getOption3().trim(), q.getOption4().trim());
        if (options.stream().noneMatch(o -> o.equalsIgnoreCase(q.getRightAnswer().trim())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "rightAnswer must exactly match one of the four options");
    }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
