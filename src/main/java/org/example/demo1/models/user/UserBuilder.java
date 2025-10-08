package org.example.demo1.models.user;

import java.time.LocalDate;

public interface UserBuilder {
    UserBuilder login(String login);
    UserBuilder password(String password);
    UserBuilder date(LocalDate date);
    User build();
}
