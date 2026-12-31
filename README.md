# Güvenli Spring Boot Uygulaması ve Otomatik Güvenlik Testi Hattı

Kayıt, giriş ve çıkış yapılabilen bir web uygulaması.

## Teknolojiler
- Java 21, Spring Boot 4.1.2
- Spring Security (form tabanlı giriş)
- Spring Data JPA, H2 (dosya tabanlı veritabanı)
- Maven (Maven Wrapper dahil)

## Özellikler
- Kullanıcı adı ve parola ile kayıt (`/register`)
- Giriş (`/login`) ve çıkış
- Girişsiz kullanıcılar korumalı sayfalardan giriş sayfasına yönlendirilir

## Güvenlik özellikleri
- Parolalar BCrypt ile saklanır (en az 15, en fazla 72 karakter).
- 5 hatalı girişte hesap 15 dakika kilitlenir.
- Giriş hatalarında kullanıcının var olup olmadığı belli edilmez.
- Tüm formlarda CSRF koruması açıktır.
- Güvenlik başlıkları (Content-Security-Policy, Permissions-Policy, Cross-Origin-* başlıkları) ve SameSite çerez ayarı vardır.

## Çalıştırma
JDK 21 veya üstü gerekir.

    .\mvnw.cmd spring-boot:run

Ardından http://localhost:8080/register adresini açın. Kayıt olduktan sonra http://localhost:8080/login adresinden giriş yapabilirsiniz.

Veriler `data/` klasöründe saklanır (Git'e eklenmez). Uygulama açıkken aynı veritabanını kullanan ikinci bir işlem başlatılamaz.

## Test
Testleri çalıştırmak için:

    .\mvnw.cmd test

Testler bellek içi H2 veritabanı kullanır, `data/` klasöründeki gerçek verilere dokunmaz.

Kapsanan senaryolar (10 test):
- Girişsiz erişim giriş sayfasına yönlendirilir
- Başarılı kayıt, parolanın BCrypt ile saklanması
- Aynı kullanıcı adıyla ikinci kayıt reddedilir
- Kısa parola ile kayıt reddedilir
- Doğru parola ile giriş başarılı
- Yanlış parola ve olmayan kullanıcı ile giriş başarısız
- Çıkış yapınca oturum sonlanır
- Hesap kilitleme (`LockoutTest`)

## Güvenlik testi hattı (GitHub Actions)
- MockMvc testleri
- CodeQL (statik analiz)
- OSV-Scanner (bağımlılık taraması)
- Gitleaks (sır taraması)
- OWASP ZAP (dinamik tarama)

## Notlar
- Bir sayfa uzun süre açık kalırsa ya da uygulama yeniden başlatılırsa, formu göndermeden önce sayfayı yenileyin. Aksi halde CSRF anahtarı geçersiz olur ve 403 hatası alınır.