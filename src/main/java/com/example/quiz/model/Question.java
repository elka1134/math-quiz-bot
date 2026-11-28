package com.example.quiz.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

public abstract class Question {
    private final String text;

    public Question(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public abstract boolean checkAnswer(String userAnswer);

    public abstract InlineKeyboardMarkup buildKeyboard();
}