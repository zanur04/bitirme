package com.proje.bitirme;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class LoginListener {

    private final AppUserRepository users;

    public LoginListener(AppUserRepository users) {
        this.users = users;
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        users.findByUsername(event.getAuthentication().getName()).ifPresent(user -> {
            user.loginFailed();
            users.save(user);
        });
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        users.findByUsername(event.getAuthentication().getName()).ifPresent(user -> {
            user.loginSucceeded();
            users.save(user);
        });
    }
}
