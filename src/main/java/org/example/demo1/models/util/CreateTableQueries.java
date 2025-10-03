package org.example.demo1.models.util;

public class CreateTableQueries {
    public static final String CREATE_TABLE_USERS = """      
            CREATE TABLE IF NOT EXISTS Users (
                id_user     INTEGER PRIMARY KEY AUTOINCREMENT,
                login       TEXT NOT NULL UNIQUE,
                password    TEXT NOT NULL,
                date        TEXT
            );
            """;

    public static final String CREATE_TABLE_QUIZNAMES = """
            CREATE TABLE IF NOT EXISTS QuizNames (
                id_quiz     INTEGER PRIMARY KEY AUTOINCREMENT,
                name        TEXT UNIQUE DEFAULT 'Untitled Quiz'
            );
            """;
    public static final String CREATE_TABLE_QUESTIONS = """
            CREATE TABLE IF NOT EXISTS Questions (
                id_question INTEGER PRIMARY KEY AUTOINCREMENT,
                id_quiz     INTEGER DEFAULT NULL,
                name        TEXT DEFAULT 'Untitled Question',
                FOREIGN KEY (id_quiz) REFERENCES QuizNames(id_quiz) ON DELETE CASCADE
            );
            """;
    public static final String CREATE_TABLE_ANSWERS = """
            CREATE TABLE IF NOT EXISTS Answers (
                id_answer   INTEGER PRIMARY KEY AUTOINCREMENT,
                id_question INTEGER DEFAULT NULL,
                name        TEXT DEFAULT 'Untitled Answer',
                is_true     BOOLEAN DEFAULT 0,
                FOREIGN KEY (id_question) REFERENCES Questions(id_question) ON DELETE CASCADE
            );
            """;
    public static final String CREATE_TABLE_HISTORY = """
            CREATE TABLE IF NOT EXISTS History (
                id_history  INTEGER PRIMARY KEY AUTOINCREMENT,
                id_quiz     INTEGER DEFAULT NULL,
                id_user     INTEGER DEFAULT NULL,
                points      INTEGER DEFAULT 0,
                date        TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_quiz) REFERENCES QuizNames(id_quiz) ON DELETE CASCADE
                FOREIGN KEY (id_user) REFERENCES Users(id_user) ON DELETE CASCADE
            );
            """;
}
