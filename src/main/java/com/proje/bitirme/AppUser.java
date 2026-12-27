package com.proje.bitirme;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    // Eski kayitlar bozulmasin diye bos (null) olabilir
    private Integer failedAttempts;

    private Instant lockedUntil;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    // 5 hatali denemede hesap 15 dakika kilitlenir
    public void loginFailed() {
        failedAttempts = (failedAttempts == null ? 0 : failedAttempts) + 1;
        if (failedAttempts >= 5) {
            lockedUntil = Instant.now().plusSeconds(15 * 60);
            failedAttempts = 0;
        }
    }

    public void loginSucceeded() {
        failedAttempts = 0;
        lockedUntil = null;
    }
}
