package org.example.demo1.models.user;

import java.time.LocalDate;

public class User {
    private String login;
    private String password;
    private LocalDate date;

    public User(){
        login = "Empty";
        password = "Empty";
        date = LocalDate.now();
    }

    public User(String login, String password, LocalDate date) {
        this.login = login;
        this.password = password;
        this.date = date;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "User{" +
                "login='" + login + '\'' +
                ", password='" + password + '\'' +
                ", date=" + date +
                '}';
    }
}
