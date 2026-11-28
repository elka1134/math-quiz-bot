package com.example.quiz.service;

import com.example.quiz.model.Question;
import com.example.quiz.model.UserSession;

import java.util.*;

public class QuizService {
    private final List<Question> allQuestions;
    private final Map<Long, UserSession> sessions = new HashMap<>();
    private static final int SESSION_SIZE = 10;

    public QuizService(QuestionSource source) {
        this.allQuestions = source.loadQuestions();
    }

    public Question startSession(long chatId) {
        List<Question> shuffled = new ArrayList<>(allQuestions);
        Collections.shuffle(shuffled);

        int size = Math.min(shuffled.size(), SESSION_SIZE);
        List<Question> sessionQuestions = new ArrayList<>(shuffled.subList(0, size));

        UserSession session = new UserSession(sessionQuestions);
        sessions.put(chatId, session);
        return session.getCurrentQuestion();
    }

    public UserSession getSession(long chatId) {
        return sessions.get(chatId);
    }

    public boolean checkAnswer(long chatId, String userAnswer) {
        UserSession session = sessions.get(chatId);
        if (session == null || session.isFinished() || session.isAnsweredCurrent()) {
            return false;
        }

        Question current = session.getCurrentQuestion();
        boolean correct = current.checkAnswer(userAnswer);

        if (correct) {
            session.addPoint();
        } else {
            session.loseLife();
        }

        session.setAnsweredCurrent(true);
        return correct;
    }

    public Question nextQuestion(long chatId) {
        UserSession session = sessions.get(chatId);
        if (session == null || !session.hasNext()) {
            return null;
        }
        session.moveToNext();
        return session.getCurrentQuestion();
    }

    public void removeSession(long chatId) {
        sessions.remove(chatId);
    }
}