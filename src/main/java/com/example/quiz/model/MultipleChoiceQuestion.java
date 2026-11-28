package com.example.quiz.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

public class MultipleChoiceQuestion extends Question {
    private final List<String> options;
    private final int correctIndex;

    public MultipleChoiceQuestion(String text, List<String> options, int correctIndex) {
        super(text);
        this.options = new ArrayList<>(options);
        this.correctIndex = correctIndex;
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        try {
            int chosen = Integer.parseInt(userAnswer);
            return chosen == correctIndex;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public InlineKeyboardMarkup buildKeyboard() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (int i = 0; i < options.size(); i++) {
            InlineKeyboardButton button = new InlineKeyboardButton();
            button.setText(options.get(i));
            button.setCallbackData("ANS_" + i);
            rows.add(List.of(button));
        }

        markup.setKeyboard(rows);
        return markup;
    }

    public String getCorrectOptionText() {
        return options.get(correctIndex);
    }
}