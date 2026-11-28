package com.example.quiz.bot;

import com.example.quiz.model.MultipleChoiceQuestion;
import com.example.quiz.model.NumericQuestion;
import com.example.quiz.model.Question;
import com.example.quiz.model.UserSession;
import com.example.quiz.service.QuizService;
import com.example.quiz.service.QuizTimer;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MathQuizBot extends TelegramLongPollingBot {

    private final String botUsername;
    private final QuizService quizService;
    private final QuizTimer quizTimer = new QuizTimer();

    // Конструктор теперь принимает botOptions для настройки прокси
    public MathQuizBot(String botUsername, String botToken, QuizService quizService, DefaultBotOptions botOptions) {
        super(botOptions); // Передаем настройки прокси в родительский класс
        this.botUsername = botUsername;
        this.quizService = quizService;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        // Токен берем из переменной окружения
        return System.getenv("BOT_TOKEN");
    }

    // Этот метод вызывается, когда программа завершается (например, по Ctrl+C или Stop в IDEA)
    public void stopBot() {
        quizTimer.shutdown();
        System.out.println("Бот остановлен, таймеры выключены.");
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (text.equals("/start") || text.equals("/quiz")) {
                startQuiz(chatId);
                return;
            }

            UserSession session = quizService.getSession(chatId);
            if (session != null && !session.isFinished()
                    && !session.isAnsweredCurrent()
                    && session.getCurrentQuestion().buildKeyboard() == null) {
                handleAnswer(chatId, text, null);
            }
            return;
        }

        if (update.hasCallbackQuery()) {
            String data = update.getCallbackQuery().getData();
            long chatId = update.getCallbackQuery().getMessage().getChatId();
            Integer messageId = update.getCallbackQuery().getMessage().getMessageId();

            if (data.startsWith("ANS_")) {
                String answerIndex = data.substring(4);
                handleAnswer(chatId, answerIndex, messageId);
            }
        }
    }

    private void startQuiz(long chatId) {
        Question first = quizService.startSession(chatId);
        if (first == null) {
            sendText(chatId, "Вопросы не загружены.");
            return;
        }
        sendText(chatId, "🎮 Игра началась! У тебя 3 жизни и 10 вопросов. Удачи!");
        sendQuestion(chatId, first);
        startTimer(chatId);
    }

    private void handleAnswer(long chatId, String answer, Integer messageId) {
        UserSession session = quizService.getSession(chatId);
        if (session == null || session.isAnsweredCurrent() || session.isFinished()) return;

        quizTimer.cancel(chatId);
        boolean correct = quizService.checkAnswer(chatId, answer);
        Question current = session.getCurrentQuestion();

        String feedback;
        if (correct) {
            feedback = "Верно! ✅";
        } else {
            String correctAns = getCorrectAnswerText(current);
            if (session.getLives() <= 0) {
                feedback = "Неверно ❌. Правильный ответ: " + correctAns + "\n💀 Жизни кончились!";
            } else {
                feedback = "Неверно ❌. Правильный ответ: " + correctAns +
                        "\n❤️ Осталось жизней: " + session.getLives();
            }
        }
        sendText(chatId, feedback);

        if (messageId != null) removeKeyboard(chatId, messageId);

        if (session.isFinished()) {
            endGame(chatId, session);
        } else {
            Question next = quizService.nextQuestion(chatId);
            if (next != null) {
                sendQuestion(chatId, next);
                startTimer(chatId);
            } else {
                endGame(chatId, session);
            }
        }
    }

    private void startTimer(long chatId) {
        quizTimer.start(chatId, () -> {
            UserSession session = quizService.getSession(chatId);
            if (session == null || session.isFinished() || session.isAnsweredCurrent()) return;

            session.setAnsweredCurrent(true);
            session.loseLife();

            Question current = session.getCurrentQuestion();
            String correctAns = getCorrectAnswerText(current);
            String msg = "⏰ Время вышло! Правильный ответ: " + correctAns +
                    "\n❤️ Осталось жизней: " + session.getLives();
            sendText(chatId, msg);

            if (session.isFinished()) {
                endGame(chatId, session);
            } else {
                Question next = quizService.nextQuestion(chatId);
                if (next != null) {
                    sendQuestion(chatId, next);
                    startTimer(chatId);
                } else {
                    endGame(chatId, session);
                }
            }
        });
    }

    private void endGame(long chatId, UserSession session) {
        String reason = session.getLives() <= 0 ? "Жизни кончились!" : "Вопросы закончились!";
        sendText(chatId, "🏁 Игра окончена (" + reason + ")\n" +
                "Твой результат: " + session.getScore() + " из " + session.getTotal() + " правильных ответов.");
        quizService.removeSession(chatId);
    }

    private String getCorrectAnswerText(Question q) {
        if (q instanceof MultipleChoiceQuestion) {
            return ((MultipleChoiceQuestion) q).getCorrectOptionText();
        } else if (q instanceof NumericQuestion) {
            return ((NumericQuestion) q).getCorrectAnswer();
        }
        return "?";
    }

    private void sendQuestion(long chatId, Question question) {
        UserSession session = quizService.getSession(chatId);
        String counter = String.format("Вопрос %d/%d  |  ❤️ %d  |  ⭐ %d\n\n",
                session.getCurrentIndex() + 1,
                session.getTotal(),
                session.getLives(),
                session.getScore());

        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(counter + question.getText());

        InlineKeyboardMarkup keyboard = question.buildKeyboard();
        if (keyboard != null) msg.setReplyMarkup(keyboard);

        try { execute(msg); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    private void removeKeyboard(long chatId, int messageId) {
        EditMessageReplyMarkup edit = new EditMessageReplyMarkup();
        edit.setChatId(String.valueOf(chatId));
        edit.setMessageId(messageId);
        edit.setReplyMarkup(null);
        try { execute(edit); } catch (TelegramApiException e) { /* ignore */ }
    }

    private void sendText(long chatId, String text) {
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(text);
        try { execute(msg); } catch (TelegramApiException e) { e.printStackTrace(); }
    }
}