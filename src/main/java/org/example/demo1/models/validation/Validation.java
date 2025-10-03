package org.example.demo1.models.validation;

import java.time.LocalDate;
import java.time.Period;

public class Validation {
    public static final int MIN_CHARS_FOR_PASSWORD = 8;
    public static final int MIN_CHARS_FOR_LOGIN = 4;
    public static final int MIN_YEARS_FOR_USER = 5;
    public static final int MAX_YEARS_FOR_USER = 110;

    public static boolean checkPassword(String password) {
        if (password.contains(" ")) return false;
        return password.matches(String.format(".{%d,}", MIN_CHARS_FOR_PASSWORD));
    }

    public static boolean checkLogin(String login) {
        if (login.contains(" ")) return false;
        return login.matches(String.format(".{%d,}", MIN_CHARS_FOR_LOGIN));
    }

    public static boolean checkBirthday(LocalDate date) {
        if (date == null) {
            return false;
        }

        LocalDate today = LocalDate.now();

        if (date.isAfter(today)) {
            return false;
        }

        int years = Period.between(date, today).getYears();
        if (years < MIN_YEARS_FOR_USER || years > MAX_YEARS_FOR_USER) {
            return false;
        }

        return true;
    }
}
