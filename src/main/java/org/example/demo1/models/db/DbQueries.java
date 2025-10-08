package org.example.demo1.models.db;

import org.example.demo1.models.quiz.History;
import org.example.demo1.models.quiz.Quiz;
import org.example.demo1.models.user.DefaultUserBuilder;
import org.example.demo1.models.user.User;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DbQueries {
    private final Connection connection;

    public DbQueries(Connection connection) {
        this.connection = connection;
    }

    public List<User> selectUsers() {
        try {
            Statement stmt = connection.createStatement();
            String sql = "SELECT login, password, date FROM Users";
            ResultSet rs = stmt.executeQuery(sql);

            List<User> users = new ArrayList<>();
            while (rs.next()) {
                String login = rs.getString("login");
                String password = rs.getString("password");
                String date = rs.getString("date");
                User newUser = new DefaultUserBuilder()
                        .login(login)
                        .password(password)
                        .date(LocalDate.parse(date)).build();
                users.add(newUser);
            }
            return users;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    public User getUser(String login) {
        String sql = "SELECT login, password, date FROM Users WHERE login = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String userLogin = rs.getString("login");
                String password = rs.getString("password");
                String date = rs.getString("date");
                return new DefaultUserBuilder()
                        .login(userLogin)
                        .password(password)
                        .date(LocalDate.parse(date)).build();
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null; // Користувача не знайдено
    }

    public boolean isUserExist(String login) {
        String sql = "SELECT COUNT(*) FROM Users WHERE login = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public boolean isPasswordValid(String login, String password) {
        String sql = "SELECT password FROM Users WHERE login = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                return storedPassword.equals(password);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public boolean insertUser(User user) {
        String login = user.getLogin();
        String password = user.getPassword();
        LocalDate date = user.getDate();

        String sql = """
                INSERT INTO Users(login, password, date) VALUES (?, ?, ?)
                ON CONFLICT(login) DO UPDATE SET
                password = excluded.password,
                date = excluded.date
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, login);
            pstmt.setString(2, password);
            pstmt.setString(3, date.toString());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public Quiz getQuiz() {
        Map<String, Map<String, Map<String, Boolean>>> quizAndQuestions = new HashMap<>();

        try (
                PreparedStatement quizStmt = connection.prepareStatement("SELECT id_quiz, name FROM QuizNames");
                ResultSet quizRs = quizStmt.executeQuery()
        ) {
            while (quizRs.next()) {
                int quizId = quizRs.getInt("id_quiz");
                String quizName = quizRs.getString("name");

                // карта для вопросов в этом квизе
                Map<String, Map<String, Boolean>> questionsMap = new HashMap<>();

                // запрос вопросов для квиза
                try (PreparedStatement questionStmt = connection.prepareStatement("""
                            SELECT id_question, name
                            FROM Questions
                            WHERE id_quiz = ?;
                        """)) {
                    questionStmt.setInt(1, quizId);

                    try (ResultSet questionRs = questionStmt.executeQuery()) {
                        while (questionRs.next()) {
                            int questionId = questionRs.getInt("id_question");
                            String questionName = questionRs.getString("name");

                            // карта для ответов к вопросу
                            Map<String, Boolean> answersMap = new HashMap<>();

                            // запрос ответов для вопроса
                            try (PreparedStatement answerStmt = connection.prepareStatement("""
                                        SELECT name, is_true
                                        FROM Answers
                                        WHERE id_question = ?;
                                    """)) {
                                answerStmt.setInt(1, questionId);

                                try (ResultSet answerRs = answerStmt.executeQuery()) {
                                    while (answerRs.next()) {
                                        String answerName = answerRs.getString("name");
                                        boolean isTrue = answerRs.getBoolean("is_true");
                                        answersMap.put(answerName, isTrue);
                                    }
                                }
                            }

                            // добавляем вопрос с его ответами
                            questionsMap.put(questionName, answersMap);
                        }
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                // добавляем квиз с его вопросами
                quizAndQuestions.put(quizName, questionsMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return new Quiz(quizAndQuestions);
    }

    public boolean insertQuiz(String name) {
        String sql = """
                INSERT INTO QuizNames(name) VALUES (?);
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, name);
            prst.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateQuiz(String oldName, String newName) {
        String sql = "UPDATE QuizNames SET name = ? WHERE name = ?";

        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, newName);   // новое имя
            prst.setString(2, oldName);   // имя, которое хотим заменить
            int affectedRows = prst.executeUpdate();
            return affectedRows > 0; // true, если обновление прошло
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteQuiz(String name) {
        String sql = "DELETE FROM QuizNames WHERE name = ?";

        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, name);
            int affectedRows = prst.executeUpdate();
            return affectedRows > 0; // true, если что-то удалилось
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertQuestion(String quizName, String questionName) {
        String sql = """
                INSERT INTO Questions(id_quiz, name)
                VALUES ((SELECT id_quiz FROM QuizNames WHERE name = ?), ?)
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, quizName);      // имя викторины
            prst.setString(2, questionName);  // имя вопроса
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean updateQuestion(String quizName, String oldQuestionName, String newQuestionName) {
        String sql = """
                UPDATE Questions
                SET name = ?
                WHERE name = ? AND id_quiz = (SELECT id_quiz FROM QuizNames WHERE name = ?)
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, newQuestionName);  // новое имя вопроса
            prst.setString(2, oldQuestionName);  // старое имя вопроса
            prst.setString(3, quizName);         // имя викторины
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteQuestion(String quizName, String questionName) {
        String sql = """
                DELETE FROM Questions
                WHERE name = ? AND id_quiz = (SELECT id_quiz FROM QuizNames WHERE name = ?)
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, questionName); // имя вопроса
            prst.setString(2, quizName);     // имя викторины
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertAnswer(String quizName, String questionName, String answerName, boolean isTrue) {
        String sql = """
                INSERT INTO Answers(id_question, name, is_true)
                VALUES (
                    (SELECT q.id_question
                     FROM Questions q
                     JOIN QuizNames quiz ON q.id_quiz = quiz.id_quiz
                     WHERE quiz.name = ? AND q.name = ?),
                    ?, ?
                )
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, quizName);      // имя викторины
            prst.setString(2, questionName);  // имя вопроса
            prst.setString(3, answerName);    // текст ответа
            prst.setBoolean(4, isTrue);       // true/false
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAnswer(String quizName, String questionName, String oldAnswerName, String newAnswerName, boolean isTrue) {
        String sql = """
                UPDATE Answers
                SET name = ?, is_true = ?
                WHERE name = ? AND id_question = (
                    SELECT q.id_question
                    FROM Questions q
                    JOIN QuizNames quiz ON q.id_quiz = quiz.id_quiz
                    WHERE quiz.name = ? AND q.name = ?
                )
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, newAnswerName);
            prst.setBoolean(2, isTrue);
            prst.setString(3, oldAnswerName);
            prst.setString(4, quizName);
            prst.setString(5, questionName);
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAnswer(String quizName, String questionName, String answerName) {
        String sql = """
                DELETE FROM Answers
                WHERE name = ? AND id_question = (
                    SELECT q.id_question
                    FROM Questions q
                    JOIN QuizNames quiz ON q.id_quiz = quiz.id_quiz
                    WHERE quiz.name = ? AND q.name = ?
                )
                """;
        try (PreparedStatement prst = connection.prepareStatement(sql)) {
            prst.setString(1, answerName);
            prst.setString(2, quizName);
            prst.setString(3, questionName);
            return prst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean insertToHistory(History history) {
        String findUserSql = "SELECT id_user FROM Users WHERE login = ?";
        String findQuizSql = "SELECT id_quiz FROM QuizNames WHERE name = ?";
        String insertSql = """
                INSERT INTO History(id_quiz, id_user, points) VALUES(?, ?, ?);
                """;

        try (
                PreparedStatement userStmt = connection.prepareStatement(findUserSql);
                PreparedStatement quizStmt = connection.prepareStatement(findQuizSql);
                PreparedStatement insertStmt = connection.prepareStatement(insertSql)
        ) {
            // 1. ищем id_user
            userStmt.setString(1, history.login());
            ResultSet rsUser = userStmt.executeQuery();
            if (!rsUser.next()) return false;
            int userId = rsUser.getInt("id_user");

            // 2. ищем id_quiz
            quizStmt.setString(1, history.quizName());
            ResultSet rsQuiz = quizStmt.executeQuery();
            if (!rsQuiz.next()) return false;
            int quizId = rsQuiz.getInt("id_quiz");

            // 3. вставляем запись
            insertStmt.setInt(1, quizId);
            insertStmt.setInt(2, userId);
            insertStmt.setInt(3, history.points());
            insertStmt.executeUpdate();

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<History> getHistoryByLogin(String login) {
        String sql = """
                SELECT u.login, q.name AS quizName, h.points, h.date
                FROM History h
                JOIN Users u ON h.id_user = u.id_user
                JOIN QuizNames q ON h.id_quiz = q.id_quiz
                WHERE u.login = ?
                ORDER BY h.date DESC;
                """;

        List<History> historyList = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String dateStr = rs.getString("date"); // "2025-09-28 12:34:56"
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

                    historyList.add(new History(
                            rs.getString("login"),
                            rs.getString("quizName"),
                            rs.getInt("points"),
                            dateTime
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return historyList;
    }

    public List<History> getTopByQuiz(String quizName) {
        String sql = """
                    SELECT u.login, q.name AS quizName, MAX(h.points) AS points, MAX(h.date) AS date
                        FROM History h
                        JOIN Users u ON h.id_user = u.id_user
                        JOIN QuizNames q ON h.id_quiz = q.id_quiz
                        WHERE q.name = ?
                        GROUP BY u.login, q.name
                        ORDER BY points DESC, date ASC
                        LIMIT 20;
                """;

        List<History> historyList = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, quizName);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String dateStr = rs.getString("date"); // "2025-09-28 12:34:56"
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

                    historyList.add(new History(
                            rs.getString("login"),
                            rs.getString("quizName"),
                            rs.getInt("points"),
                            dateTime
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return historyList;
    }
}
