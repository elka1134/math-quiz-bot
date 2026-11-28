package com.example.quiz.service;

import com.example.quiz.model.Question;
import java.util.List;

public interface QuestionSource {
    List<Question> loadQuestions();
}