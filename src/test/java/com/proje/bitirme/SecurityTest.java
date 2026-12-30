package com.proje.bitirme;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    private static final String PAROLA = "GucluParola12345!";

    @Autowired
    MockMvc mvc;

    @Autowired
    AppUserRepository users;

    @Autowired
    PasswordEncoder encoder;

    private String yeniKullaniciAdi() {
        return "test_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String kullaniciOlustur() {
        String ad = yeniKullaniciAdi();
        users.save(new AppUser(ad, encoder.encode(PAROLA)));
        return ad;
    }

    @Test
    void girisYapmadanErisilemez() throws Exception {
        mvc.perform(get("/api/test").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void olmayanKullaniciIleGirisBasarisiz() throws Exception {
        mvc.perform(formLogin().user("yok_boyle_biri").password("yanlis"))
            .andExpect(unauthenticated())
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void basariliKayit() throws Exception {
        String ad = yeniKullaniciAdi();

        mvc.perform(post("/register")
                .param("username", ad)
                .param("password", PAROLA)
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));

        AppUser kayit = users.findByUsername(ad).orElseThrow();
        assertNotEquals(PAROLA, kayit.getPasswordHash());
        assertTrue(kayit.getPasswordHash().startsWith("$2"), "Parola BCrypt ile saklanmali");
    }

    @Test
    void ayniKullaniciAdiylaIkinciKayitReddedilir() throws Exception {
        String ad = kullaniciOlustur();

        mvc.perform(post("/register")
                .param("username", ad)
                .param("password", PAROLA)
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(model().attributeExists("error"));

        assertEquals(1, users.findAll().stream()
            .filter(u -> u.getUsername().equals(ad)).count());
    }

    @Test
    void kisaParolaIleKayitReddedilir() throws Exception {
        String ad = yeniKullaniciAdi();

        mvc.perform(post("/register")
                .param("username", ad)
                .param("password", "kisa123")
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(model().attributeExists("error"));

        assertTrue(users.findByUsername(ad).isEmpty());
    }

    @Test
    void dogruParolaIleGirisBasarili() throws Exception {
        String ad = kullaniciOlustur();

        mvc.perform(formLogin().user(ad).password(PAROLA))
            .andExpect(authenticated().withUsername(ad))
            .andExpect(redirectedUrl("/"));
    }

    @Test
    void varOlanKullaniciylaYanlisParolaBasarisiz() throws Exception {
        String ad = kullaniciOlustur();

        mvc.perform(formLogin().user(ad).password("YanlisParola12345!"))
            .andExpect(unauthenticated())
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void cikisYapincaOturumSonlanir() throws Exception {
        String ad = kullaniciOlustur();

        MockHttpSession session = (MockHttpSession) mvc
            .perform(formLogin().user(ad).password(PAROLA))
            .andExpect(authenticated().withUsername(ad))
            .andReturn().getRequest().getSession();

        mvc.perform(post("/logout").session(session).with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?logout"))
            .andExpect(unauthenticated());
    }
}