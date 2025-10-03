package org.example.demo1.models.quiz;

import java.time.LocalDateTime;

public record History(String login, String quizName, int points, LocalDateTime date) {
}
