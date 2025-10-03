package org.example.demo1.models.db;

import org.example.demo1.models.util.ColorLogger;
import org.example.demo1.models.util.CreateTableQueries;
import org.example.demo1.models.util.DefaultValuesQueries;

import java.sql.*;

public class DbConnection {
    private static final String URL = "jdbc:sqlite:viktorina.db";
    private static Connection connection;

    private DbConnection(){}

    static {
        getConnection();
        createTables();
        insertDefaultValues();
    }

    public static Connection getConnection(){
        if (connection != null) {
            return connection;
        }
        try {
            connection = DriverManager.getConnection(URL);
            ColorLogger.success("Є підключення до БД");
            return connection;
        } catch (SQLException e) {
            ColorLogger.error("Помилка в підключенні до БД");
        }
        return null;
    }

    private static void createTables() {
        String enablePragma = "PRAGMA foreign_keys = ON;";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(enablePragma);
            stmt.execute(CreateTableQueries.CREATE_TABLE_USERS);
            stmt.execute(CreateTableQueries.CREATE_TABLE_QUIZNAMES);
            stmt.execute(CreateTableQueries.CREATE_TABLE_QUESTIONS);
            stmt.execute(CreateTableQueries.CREATE_TABLE_ANSWERS);
            stmt.execute(CreateTableQueries.CREATE_TABLE_HISTORY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void insertDefaultValues(){
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(DefaultValuesQueries.INSERT_DEFAULT_USERS);
//            stmt.execute(DefaultValuesQueries.INSERT_DEFAULT_QUIZNAMES);
//            stmt.execute(DefaultValuesQueries.INSERT_DEFAULT_QUESTIONS);
//            stmt.execute(DefaultValuesQueries.INSERT_DEFAULT_ANSWERS);
//            stmt.execute(DefaultValuesQueries.INSERT_DEFAULT_HISTORY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
