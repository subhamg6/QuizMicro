package com.subham.question_service.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String questionTitle;
    private String option1;
    private String option2;
    private String option3;
    private String option4;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String rightAnswer;
    private String difficultylevel;
    private String category;
}
