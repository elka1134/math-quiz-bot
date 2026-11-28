package com.example.quiz.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

public class NumericQuestion extends Question {
    private final String correctAnswer;

    public NumericQuestion(String text, String correctAnswer) {
        super(text);
        this.correctAnswer = correctAnswer.trim();
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        return userAnswer.trim().equalsIgnoreCase(correctAnswer);
    }

    @Override
    public InlineKeyboardMarkup buildKeyboard() {
        return null;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }
}