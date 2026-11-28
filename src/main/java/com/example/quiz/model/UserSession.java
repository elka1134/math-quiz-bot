package com.example.quiz.model;

import java.util.List;

public class UserSession {
    private final List<Question> questions;
    private int currentIndex = 0;
    private int score = 0;
    private int lives = 3;
    private boolean answeredCurrent = false;

    public UserSession(List<Question> questions) {
        this.questions = questions;
    }

    public Question getCurrentQuestion() {
        if (isFinished() || currentIndex >= questions.size()) {
            return null;
        }
        return questions.get(currentIndex);
    }

    public boolean hasNext() {
        return (currentIndex + 1 < questions.size()) && lives > 0;
    }

    public void moveToNext() {
        currentIndex++;
        answeredCurrent = false;
    }

    public void addPoint() {
        score++;
    }

    public void loseLife() {
        lives--;
    }

    public int getLives() {
        return lives;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTotal() {
        return questions.size();
    }

    public int getScore() {
        return score;
    }

    public boolean isAnsweredCurrent() {
        return answeredCurrent;
    }

    public void setAnsweredCurrent(boolean answeredCurrent) {
        this.answeredCurrent = answeredCurrent;
    }

    public boolean isFinished() {
        return lives <= 0 || currentIndex >= questions.size();
    }
}