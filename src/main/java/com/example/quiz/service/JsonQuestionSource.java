package com.example.quiz.service;

import com.example.quiz.model.MultipleChoiceQuestion;
import com.example.quiz.model.NumericQuestion;
import com.example.quiz.model.Question;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class JsonQuestionSource implements QuestionSource {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public List<Question> loadQuestions() {
        List<Question> result = new ArrayList<>();

        try (InputStream is = getClass().getResourceAsStream("/questions.json")) {
            if (is == null) {
                throw new RuntimeException("questions.json не найден в resources");
            }

            JsonNode root = mapper.readTree(is);
            for (JsonNode node : root) {
                String type = node.get("type").asText();
                String text = node.get("text").asText();

                if ("MULTIPLE_CHOICE".equals(type)) {
                    List<String> options = new ArrayList<>();
                    for (JsonNode opt : node.get("options")) {
                        options.add(opt.asText());
                    }
                    int correctIndex = node.get("correctIndex").asInt();
                    result.add(new MultipleChoiceQuestion(text, options, correctIndex));
                } else if ("NUMERIC".equals(type)) {
                    String correctAnswer = node.get("correctAnswer").asText();
                    result.add(new NumericQuestion(text, correctAnswer));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки вопросов", e);
        }

        return result;
    }
}