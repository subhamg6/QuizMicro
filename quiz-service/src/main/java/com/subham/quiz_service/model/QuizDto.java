package com.subham.quiz_service.model;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
public class QuizDto {
    private String categoryName;
    private Integer numQuestions;
    private String title;
}
