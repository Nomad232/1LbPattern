package org.example.demo1.models.util;

public class DefaultValuesQueries {
    public static final String INSERT_DEFAULT_USERS = """
        INSERT OR IGNORE INTO Users (login, password, date)
        VALUES ('user', '12345678', DATE('now'));
    """;

    public static final String INSERT_DEFAULT_QUIZNAMES = """
        INSERT OR IGNORE INTO QuizNames DEFAULT VALUES;
    """;

    public static final String INSERT_DEFAULT_QUESTIONS = """
        INSERT OR IGNORE INTO Questions DEFAULT VALUES;
    """;

    public static final String INSERT_DEFAULT_ANSWERS = """
        INSERT OR IGNORE INTO Answers DEFAULT VALUES;
    """;

    public static final String INSERT_DEFAULT_HISTORY = """
        INSERT OR IGNORE INTO History DEFAULT VALUES;
    """;
}
