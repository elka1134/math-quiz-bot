package com.example.quiz;

import com.example.quiz.bot.MathQuizBot;
import com.example.quiz.service.JsonQuestionSource;
import com.example.quiz.service.QuestionSource;
import com.example.quiz.service.QuizService;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) {
        String token = System.getenv("BOT_TOKEN");
        String username = System.getenv("BOT_USERNAME");

        if (token == null || username == null) {
            System.err.println("Установи переменные окружения BOT_TOKEN и BOT_USERNAME");
            return;
        }

        QuestionSource source = new JsonQuestionSource();
        QuizService quizService = new QuizService(source);

        // --- НАСТРОЙКА ПРОКСИ (Happ на порту 10808) ---
        DefaultBotOptions botOptions = new DefaultBotOptions();
        botOptions.setProxyHost("127.0.0.1");
        botOptions.setProxyPort(10808);
        botOptions.setProxyType(DefaultBotOptions.ProxyType.SOCKS5);
        // -----------------------------------------------

        MathQuizBot bot = new MathQuizBot(username, token, quizService, botOptions);

        // Добавляем хук для корректного завершения таймеров при остановке программы
        Runtime.getRuntime().addShutdownHook(new Thread(bot::stopBot));

        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(bot);
            System.out.println("Бот запущен!");
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}