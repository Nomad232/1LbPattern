package org.example.demo1.models.user;

import java.time.LocalDate;

public class DefaultUserBuilder implements UserBuilder{
    private User user = new User();
    @Override
    public UserBuilder login(String login) {
        user.setLogin(login);
        return this;
    }

    @Override
    public UserBuilder password(String password) {
        user.setPassword(password);
        return this;
    }

    @Override
    public UserBuilder date(LocalDate date) {
        user.setDate(date);
        return this;
    }

    @Override
    public User build() {
        return user;
    }
}
