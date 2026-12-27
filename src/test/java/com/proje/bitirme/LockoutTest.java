package com.proje.bitirme;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test")
@AutoConfigureMockMvc
class LockoutTest {

    static final String PAROLA = "dogru-parola-123456";

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void dogruParolaIleGirisYapilir() throws Exception {
        users.save(new AppUser("ayse", encoder.encode(PAROLA)));

        mvc.perform(formLogin().user("ayse").password(PAROLA))
           .andExpect(authenticated());
    }

    @Test
    void besHataliDenemedenSonraHesapKilitlenir() throws Exception {
        users.save(new AppUser("ali", encoder.encode(PAROLA)));

        for (int i = 0; i < 5; i++) {
            mvc.perform(formLogin().user("ali").password("yanlis"))
               .andExpect(unauthenticated());
        }
        mvc.perform(formLogin().user("ali").password(PAROLA))
           .andExpect(unauthenticated());
    }
}