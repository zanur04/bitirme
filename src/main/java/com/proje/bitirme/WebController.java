package com.proje.bitirme;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public WebController(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        model.addAttribute("username", principal.getName());
        return "home";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           Model model) {
        // BCrypt en fazla 72 bayt kabul eder
        if (username.isBlank() || password.length() < 15
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("error", "Kullanıcı adı boş olamaz, parola 15-72 karakter olmalı.");
            return "register";
        }
        if (users.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Bu kullanıcı adı alınmış.");
            return "register";
        }
        users.save(new AppUser(username, encoder.encode(password)));
        return "redirect:/login";
    }
}
